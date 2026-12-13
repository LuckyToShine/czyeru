package app.czyeru.patches.shazam

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SHAZAM
import app.czyeru.util.findMutableMethodOf
import app.czyeru.util.readOnly
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/czyeru/extension/shazam/ShareLinks;"
private const val EXTENSION_PACKAGE_PREFIX = "Lapp/czyeru/"
private const val EXTRA_TEXT = "android.intent.extra.TEXT"

private const val INTENT = "Landroid/content/Intent;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val STRING = "Ljava/lang/String;"

/**
 * An Android call that can carry a shared link, and the extension method with the same
 * arguments that cleans the link before making that call.
 *
 * @param isStatic Whether the original call is static. A virtual call becomes a static call
 *                 whose first argument is the instance, so the registers stay the same.
 * @param onlyNextToExtraText Only replace the call in methods that also load the
 *                            `android.intent.extra.TEXT` key, so putExtra calls for anything else
 *                            stay untouched.
 */
private class ShareCall(
    val definingClass: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val isStatic: Boolean,
    val onlyNextToExtraText: Boolean = false,
) {
    val extensionDescriptor = buildString {
        append(EXTENSION_CLASS_DESCRIPTOR).append("->").append(name).append('(')
        if (!isStatic) append(definingClass)
        parameters.forEach { append(it) }
        append(')').append(returnType)
    }

    fun matches(instruction: Instruction): Boolean {
        val opcodes = if (isStatic) STATIC_INVOKES else VIRTUAL_INVOKES
        if (instruction.opcode !in opcodes) return false
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
        return reference.definingClass == definingClass &&
            reference.name == name &&
            reference.returnType == returnType &&
            reference.parameterTypes.map { it.toString() } == parameters
    }
}

private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val VIRTUAL_INVOKES = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)

private val SHARE_CALLS = listOf(
    // The system share sheet.
    ShareCall(INTENT, "createChooser", listOf(INTENT, CHAR_SEQUENCE), INTENT, isStatic = true),
    ShareCall(
        INTENT,
        "createChooser",
        listOf(INTENT, CHAR_SEQUENCE, "Landroid/content/IntentSender;"),
        INTENT,
        isStatic = true,
    ),
    // Copy link.
    ShareCall("Landroid/content/ClipData;", "newPlainText", listOf(CHAR_SEQUENCE, CHAR_SEQUENCE), "Landroid/content/ClipData;", isStatic = true),
    // Sharing straight to one app (for example Instagram or WhatsApp) skips the share sheet.
    ShareCall(INTENT, "putExtra", listOf(STRING, STRING), INTENT, isStatic = false, onlyNextToExtraText = true),
    ShareCall(INTENT, "putExtra", listOf(STRING, CHAR_SEQUENCE), INTENT, isStatic = false, onlyNextToExtraText = true),
)

private fun Instruction.loadsExtraText() =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == EXTRA_TEXT

/** The same call, sent to the extension method with the same registers. */
private fun Instruction.toExtensionCall(call: ShareCall): String = when (this) {
    is RegisterRangeInstruction -> {
        val last = startRegister + registerCount - 1
        "invoke-static/range { v$startRegister .. v$last }, ${call.extensionDescriptor}"
    }
    is FiveRegisterInstruction -> {
        val registers = listOf(registerC, registerD, registerE, registerF, registerG)
            .take(registerCount)
            .joinToString { "v$it" }
        "invoke-static { $registers }, ${call.extensionDescriptor}"
    }
    else -> throw PatchException("Unexpected invoke instruction: $opcode")
}

@Suppress("unused")
val cleanShareLinksPatch = bytecodePatch(
    name = "Clean share links",
    description = "Removes tracking parameters from the links Shazam shares or copies, such as " +
        "referrer on shazam.com links and Apple's campaign codes on Apple Music links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHAZAM)

    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger("ShazamCleanShareLinks")
        var replaced = 0

        classDefForEach { classDef ->
            // The extension calls the real methods, so its own calls must stay as they are.
            if (classDef.type.startsWith(EXTENSION_PACKAGE_PREFIX)) return@classDefForEach

            classDef.methods.forEach methods@{ method ->
                val instructions = method.readOnly().implementation?.instructions?.toList() ?: return@methods
                val hasExtraText = instructions.any { it.loadsExtraText() }
                val found = instructions.any { instruction ->
                    SHARE_CALLS.any { call -> (!call.onlyNextToExtraText || hasExtraText) && call.matches(instruction) }
                }
                if (!found) return@methods

                val mutableMethod = mutableClassDefBy(classDef).findMutableMethodOf(method)
                val mutableInstructions = mutableMethod.instructions
                for (index in mutableInstructions.size - 1 downTo 0) {
                    val instruction = mutableInstructions[index]
                    val call = SHARE_CALLS.firstOrNull {
                        (!it.onlyNextToExtraText || hasExtraText) && it.matches(instruction)
                    } ?: continue
                    mutableMethod.replaceInstruction(index, instruction.toExtensionCall(call))
                    replaced++
                }
            }
        }

        if (replaced == 0) {
            throw PatchException("Found no share or copy calls to clean. This Shazam build may share links another way.")
        }
        logger.info("Clean share links: $replaced share and copy calls now clean their links")
    }
}
