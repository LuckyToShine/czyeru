package app.czyeru.patches.simpletimetracker

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MATERIAL_YOU = "Lapp/czyeru/extension/simpletimetracker/MaterialYou;"
private const val MORPHE_SETTINGS = "Lapp/czyeru/extension/simpletimetracker/MorpheSettings;"

/** Theme attribute to its stock value and its expressive value. */
private val CORNERS = mapOf(
    "morpheCornerCard" to ("@dimen/record_type_card_corner_radius" to "16dp"),
    "morpheCornerButton" to ("@dimen/button_corner_radius" to "20dp"),
    "morpheCornerInput" to ("@dimen/input_field_corner_radius" to "16dp"),
    // Settings cards are drawn as 14dp end caps, so a larger radius would be cut off.
    "morpheCornerSettings" to ("8dp" to "14dp"),
)

/** Layout corner attributes that read a stock dimen, rewritten to read the matching theme attribute. */
private val LAYOUT_CORNER = Regex(
    "((?:cardCornerRadius|cornerRadius)=\")@dimen/(record_type_card_corner_radius|button_corner_radius|input_field_corner_radius)\""
)
private val LAYOUT_ATTR = mapOf(
    "record_type_card_corner_radius" to "morpheCornerCard",
    "button_corner_radius" to "morpheCornerButton",
    "input_field_corner_radius" to "morpheCornerInput",
)

/** Overlay name to items, written to values-v31 because system_accent and system_neutral need Android 12. */
private val DYNAMIC_OVERLAYS = mapOf(
    "MorpheYouAccentLight" to mapOf(
        "colorPrimary" to "accent1_600",
        "colorPrimaryVariant" to "accent1_700",
        "colorSecondary" to "accent2_600",
        "appActiveColor" to "accent1_700",
        "appActiveGradientEndColor" to "accent1_600",
        "appFabBackgroundColor" to "accent1_100",
        "appFabContentColor" to "accent1_700",
        "appTabSelectedColor" to "accent1_600",
        "appTabUnselectedColor" to "neutral2_400",
        "appInactiveColor" to "neutral2_300",
        "appControlColor" to "neutral2_300",
    ),
    "MorpheYouAccentDark" to mapOf(
        "colorPrimary" to "accent1_200",
        "colorPrimaryVariant" to "accent1_300",
        "colorSecondary" to "accent2_200",
        "appActiveColor" to "accent1_800",
        "appActiveGradientEndColor" to "accent1_700",
        "appFabBackgroundColor" to "accent2_800",
        "appFabContentColor" to "accent1_100",
        "appTabSelectedColor" to "accent1_200",
        "appTabUnselectedColor" to "neutral2_500",
        "appInactiveColor" to "neutral2_700",
        "appControlColor" to "neutral2_700",
    ),
    "MorpheYouSurfaceLight" to mapOf(
        "android:colorBackground" to "neutral1_10",
        "appBackgroundColor" to "neutral1_10",
        "appBackgroundDialogColor" to "neutral1_10",
        "appCardBackgroundColor" to "neutral2_50",
        "appButtonOnCardBackgroundColor" to "neutral1_10",
        "appDividerColor" to "neutral2_100",
    ),
    "MorpheYouSurfaceDark" to mapOf(
        "android:colorBackground" to "neutral1_900",
        "appBackgroundColor" to "neutral1_900",
        "appBackgroundDialogColor" to "neutral1_800",
        "appCardBackgroundColor" to "neutral1_800",
        "appButtonOnCardBackgroundColor" to "neutral1_900",
    ),
)

private fun Document.styles() = getElementsByTagName("style").let { nodes ->
    (0 until nodes.length).map { nodes.item(it) as Element }
}

private fun Element.setItem(name: String, value: String) {
    val items = getElementsByTagName("item")
    val item = (0 until items.length).map { items.item(it) as Element }.firstOrNull { it.getAttribute("name") == name }
        ?: ownerDocument.createElement("item").also {
            it.setAttribute("name", name)
            appendChild(it)
        }
    item.textContent = value
}

private fun Document.addStyle(name: String, items: Map<String, String>) {
    documentElement.appendChild(createElement("style").apply {
        setAttribute("name", name)
        setAttribute("parent", "")
        items.forEach { (key, value) -> setItem(key, value) }
    })
}

private val materialYouResourcePatch = resourcePatch {
    execute {
        document("res/values/attrs.xml").use { doc ->
            CORNERS.keys.forEach { name ->
                doc.documentElement.appendChild(doc.createElement("attr").apply {
                    setAttribute("name", name)
                    setAttribute("format", "dimension")
                })
            }
        }

        // Stock corner values on every theme a layout can be inflated with (AppThemeStarting is the application
        // theme, used by widgets), then Material 3 clones of the two activity themes.
        var themes = 0
        for (path in listOf("res/values/styles.xml", "res/values-v29/styles.xml")) {
            if (!get(path, false).exists()) continue
            document(path).use { doc ->
                for (style in doc.styles()) {
                    val name = style.getAttribute("name")
                    if (name !in setOf("AppTheme", "AppThemeDark", "AppThemeStarting")) continue
                    CORNERS.forEach { (attr, values) -> style.setItem(attr, values.first) }
                    if (name == "AppThemeStarting") continue
                    themes++

                    val clone = style.cloneNode(true) as Element
                    val dark = name == "AppThemeDark"
                    val cloneName = if (dark) "AppThemeDarkMorpheM3" else "AppThemeMorpheM3"
                    clone.setAttribute("name", cloneName)
                    clone.setAttribute(
                        "parent",
                        if (dark) "@style/Theme.Material3.Dark.NoActionBar" else "@style/Theme.Material3.Light.NoActionBar"
                    )
                    clone.setItem("appCurrentTheme", "@style/$cloneName")
                    // The M3 default card style is outlined; the app's cards are designed as elevated.
                    clone.setItem("materialCardViewStyle", "@style/Widget.Material3.CardView.Elevated")
                    style.parentNode.insertBefore(clone, style.nextSibling)
                }

                for (style in doc.styles()) {
                    if (style.getAttribute("name") == "SettingsCard") {
                        style.setItem("cardCornerRadius", "?attr/morpheCornerSettings")
                    }
                }

                if (path == "res/values/styles.xml") {
                    doc.addStyle("MorpheExpressiveShapes", CORNERS.mapValues { it.value.second })
                    // Empty fallbacks so the overlay names resolve below Android 12; the extension skips them there.
                    DYNAMIC_OVERLAYS.keys.forEach { doc.addStyle(it, emptyMap()) }
                }
            }
        }
        if (themes < 2) throw PatchException("AppTheme and AppThemeDark not found in res/values/styles.xml.")

        val v31 = "res/values-v31/styles.xml"
        if (!get(v31, false).exists()) {
            get(v31).apply {
                parentFile.mkdirs()
                writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
            }
        }
        document(v31).use { doc ->
            DYNAMIC_OVERLAYS.forEach { (name, items) ->
                doc.addStyle(name, items.mapValues { "@android:color/system_${it.value}" })
            }
        }

        var rewritten = 0
        get("res").listFiles { file -> file.isDirectory && file.name.startsWith("layout") }.orEmpty()
            .flatMap { it.listFiles { file -> file.extension == "xml" }.orEmpty().toList() }
            .forEach { file ->
                val text = file.readText()
                val patched = LAYOUT_CORNER.replace(text) { "${it.groupValues[1]}?attr/${LAYOUT_ATTR[it.groupValues[2]]}\"" }
                if (patched != text) {
                    file.writeText(patched)
                    rewritten++
                }
            }
        if (rewritten == 0) throw PatchException("No layout corner radius references found.")
    }
}

@Suppress("unused")
val morpheSettingsPatch = bytecodePatch(
    name = "Morphe settings",
    description = "Adds a Morphe row to Settings, in place of Rate Us, to turn the theme patches on and off.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    // The row reuses SettingsBlock.RateUs: the list keys rows by block, so the Rate Us row must be gone.
    dependsOn(hideRateUsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        SettingsRatingExecuteFingerprint.method.apply {
            val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.isEmpty()) throw PatchException("SettingsRatingViewDataInteractor.execute has no return-object.")
            returns.reversed().forEach { (index, insn) ->
                val register = (insn as OneRegisterInstruction).registerA
                addInstruction(index, "invoke-static {v$register}, $MORPHE_SETTINGS->addEntry(Ljava/util/List;)V")
            }
        }

        SettingsRatingOnRateClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MORPHE_SETTINGS->open()V
                return-void
            """
        )
    }
}

@Suppress("unused")
val materialYouPatch = bytecodePatch(
    name = "Material You",
    description = "Wallpaper colors on Android 12+, Material 3 components and expressive shapes. " +
        "Each part can be turned off in Settings > Morphe.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    dependsOn(materialYouResourcePatch, morpheSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        fun MethodReference?.isCall(name: String) = this?.name == name

        ThemeManagerSetThemeFingerprint.method.apply {
            val calls = instructions.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as? MethodReference).isCall("setTheme")
            }
            if (calls.size != 2) throw PatchException("Expected 2 setTheme calls in ThemeManager, found ${calls.size}.")
            calls.forEach { (index, insn) ->
                insn as FiveRegisterInstruction
                replaceInstruction(
                    index,
                    "invoke-static {v${insn.registerC}, v${insn.registerD}}, " +
                        "$MATERIAL_YOU->setTheme(Landroid/app/Activity;I)V"
                )
            }
        }

        ResourceRepoGetThemedAttrFingerprint.method.apply {
            val index = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as? MethodReference).isCall("getTheme")
            }
            if (index < 0) throw PatchException("ResourceRepo.getThemedAttr getTheme call not found.")
            val wrapper = (instructions[index] as FiveRegisterInstruction).registerC
            addInstruction(
                index,
                "invoke-static {v$wrapper}, $MATERIAL_YOU->prepareThemedContext(Landroid/content/Context;)V"
            )
        }
    }
}
