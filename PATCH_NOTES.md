# Patch notes: Downloads and the Hushfeed ports

This is a source review of DownloadsPatch and the patches ported from Hushfeed (`b05529fe9`), compared with that commit and with the 26 commits Hushfeed has made since.

The code compiles, but none of it has been applied to an APK or run on a device. Every "after" below is what the code should do, read from the source. A few points were also checked by dumping dex code from TikTok 48.0.2 and 48.3.2, and those say so.

Two path prefixes are used:

- `K/` is `patches/src/main/kotlin/app/czyeru/patches/tiktok/`
- `J/` is `extensions/tiktok/src/main/java/app/czyeru/extension/tiktok/`

## Applied fixes

### 1. Keep unsent messages passed half of a long as the message body

`K/misc/inbox/KeepUnsentPatch.kt:189-198`

The hooked method takes `(Map, L, J, MessageBody)`. The long fills p3 and p4, so the body is p5.

Before: the hook passed p4 as an object. Android's verifier should refuse the whole updater class, so message updates would fail with a VerifyError once the patch is in.

After: it passes p5. Hushfeed made the same fix in `fa968ddcc`.

Checked in dex: on 48.0.2 (`LX/0pFo;->LJFF`) and 48.3.2 (`LX/0r1a;->LJ`) this is an instance method with six parameter registers, so the body is p5 in both. 48.1.3 was not available.

Test: apply to 48.0.2, 48.1.3 and 48.3.2, open a chat, have the other side unsend a message, and check logcat for `VerifyError`.

### 2. "Turn off push notifications" did not drop posted notifications

`J/inbox/SuggestedVideoPushBlock.java:42`

Before: the switch skipped TikTok's push setup, but the notification filter never asked `PushShutoff.dropsFromDrawer`. Anything TikTok still posted reached the drawer.

After: the filter drops everything except ongoing and media notifications while the switch is on. With the switch off nothing changes. The comment saying the switch isn't in czyeru was out of date and is corrected.

Test: turn the switch on, restart TikTok, and send the account a message. Then check that upload progress still shows.

### 3. Nothing was told when the current video changed

`J/blockauthor/CurrentVideoAuthor.java:226-228`

Before: `TapConfirmation`, `CaptionTools` and `AuthorRegion` each had an `onVideoChanged` with no caller. "Keep captions with clear display" could never show a caption, because the current id stayed null. A first tap armed on one video was not cleared by moving to the next. The author's region could stay stale on a detail page.

After: the three calls Hushfeed makes at this point are back. They run on the main thread or post to it.

Test: turn on captions with clear display, enter clear display on a captioned video, then swipe to another.

### 4. No network counted as mobile data

`J/playback/PlaybackQuality.java:202-204`

Before: Android reports "metered" when there is no network at all, so the mobile data cap could apply after a dropout.

After: an active network is required first. `getActiveNetwork` is API 23, which is the minimum SDK. Hushfeed made the same fix in `2c519c3e7`.

Test: set a cap for mobile data only, go offline and back to Wi-Fi, and compare the quality chosen.

### 5. A sticker save reported success when it was not published

`J/download/StickerGallerySaver.java:305, 344, 429`

Before: the result of clearing `IS_PENDING` was ignored. If MediaStore refused, the user saw "saved" while the file stayed hidden, and Android removes such files later.

After: any result other than one updated row throws. The existing catch then deletes the row, and the save is reported as failed. `MediaFileWriter` already works this way.

Test: save a still, an animated and a video sticker on Android 10 and on a recent version.

### 6. Long names in non-Latin scripts could be too long for the file system

`J/download/DownloadFilenameFormatter.java:314-316`

Before: the two-argument `trimToLength` counted characters only. A name of 160 Chinese or Japanese characters is 480 bytes, over the usual 255-byte limit. The cut could also split an emoji.

After: it uses the byte-aware version already in the file, with its 200-byte limit. Names of up to 160 characters and 200 bytes are unchanged. Longer names are cut shorter than before.

Test: save an original sound whose title is long and in Chinese.

### 7. Debug logs named czyeru itself as the caller

`J/wellbeing/SessionPlaybackHold.java:388`, `J/live/LiveControls.java:258`

Before: the stack walk skipped `app.morphe.`, Hushfeed's old package, so the "caller" was always czyeru's own class.

After: it skips `app.czyeru.`. This only affects debug logs.

### 8. Hide CAPTCHA popups also hid puzzles over the user's own actions

`J/featurecontrols/FeatureControls.java:23`, `K/captchapopup/HideCaptchaPopupsPatch.kt:79`

Before: with the switch on, a puzzle raised over a follow, like or comment was hidden too, and the action failed with nothing on screen.

After: the patch depends on the request recorder, and nothing is hidden for 15 seconds after such a request goes out. The recorder also covers saves, posts, messages, gifts, purchases and sign-in changes. Hushfeed uses the same check. Its new messages and its other rules for hiding were not ported.

Checked in dex: the recorder's hook point and `Request.getPath` exist in 48.0.2 and 48.3.2, and so do the follow, like and comment paths. The patch now needs that hook point on every declared version, so on 48.1.3 and 47.x, which were not available, it would stop with an error if the hook point were missing.

Test: turn the switch on, browse until a puzzle would show, then follow or comment until one is raised. The second one must appear.

### 9. Translate comments passed a string instead of the comment list

`K/misc/translation/CommentTranslationPatch.kt:101`

Before: the hook passed `v0`, which holds a log label at that point, so Auto translate comments never received the loaded comments.

After: it reads the register from the instruction it hooks, as Comment tools does.

Checked in dex: the list is in `v5` in 48.0.2 (`LX/0IXH;->LJJIIZ`) and 48.3.2 (`LX/0vOS;->LJJIIZI`).

Test: turn on Auto translate comments and open a video with foreign comments.

### 10. Search loaded activity used names that are not in 48.0.2

`J/inbox/InboxRenderedModels.java:117`, `J/inbox/InboxQueryOwners.java:26`, `J/inbox/InboxQueryNative.java:31`

Before: the 48.0.2 names came from Hushfeed and do not exist in that build, so the search did nothing.

After: the names are the ones in the 48.0.2 APK. Most equal the ones already used for 48.1.3, so those branches were merged. The 48.1.3 values did not change.

`InboxQueryNative.java` had two more wrong names, which the audit did not list. The list update counter is `LJI` in 48.0.2, not `LJIIJ`. TikTok's visible-row helper is `LIZLLL` in both 48.0.2 and 48.3.2, not `LJFF`. The patch replaces TikTok's own call to that helper, so on both builds the call was lost even with the search off. 48.1.3 keeps `LJFF`, unchecked.

Checked in dex: 22 names and types were compared with both builds and all match, and the helper was read separately.

Test: on 48.0.2 and 48.3.2, open Activity, search for a name in the loaded rows, clear the search and scroll.

## Risky items, not applied

### High

**Start-up recovery never runs.** `K/misc/extension/SharedExtensionPatch.kt:57`, `J/download/MediaCache.java:243`

- Failure: Hushfeed calls `MediaCache.reconcileAsync` once the application context exists. The port has no such call. If TikTok is killed during a save, the user is not told, and the hidden MediaStore row and the temporary file are not cleaned up at start. `LiveSpoolRecovery.atStart` has no caller either, so an interrupted LIVE recording is not recovered.
- Trap: do not simply add the call. The port also dropped the checks in `MediaCache.reconcile` (lines 281-306) that protect recordings: `RecordingRetention.legacyCandidate`, `protectsCache` and `protectsPending`. Without them the sweep would delete recoverable recordings older than 24 hours.
- Fix: restore those three checks and the `LiveSpoolRecovery.atStart` call first. Then add a call after the context is set, as Hushfeed does with `postContextMethodName` in its `ExtensionHook`.
- Test: force-stop TikTok during a large save and during a LIVE recording, then start it again. Repeat with a recording whose file time is more than 24 hours old.

**"Show the mute button on videos" does nothing.** `J/settings/preference/categories/PlaybackPreferenceCategory.java:217`, `J/playback/FeedMute.java:228`

- Failure: the row is shown, but the button itself was not ported. `FeedMute.setMuted` has no caller, and no settings row changes `FEED_MUTED`. `FeedMute.onFeedBind` and `FeedMute.onCurrentVideo` are not called either, so a restored button would still miss most swiped videos.
- Fix: port the button and both calls together, or remove the row.
- Test: mute, swipe through ten videos, open a detail page, then unmute.

### Medium

**Dubbed videos skip the clean-video hook.** `K/interaction/downloads/DownloadsPatch.kt:73-84`

- Failure: on 48.0.2 and 48.3.2 `Aweme.getVideo` has three returns: the translated (dubbed) video, null, and the ordinary video. The hook is placed only before the last one. While a translated video is playing, its video object never reaches `patchVideoObject`, so its download can keep the watermark. The returns were read in dex; the watermark itself was not tested.
- Fix: hook every return with `addInstructionsAtControlFlowLabel`, which this file already imports, and use `invoke-static/range`. `patchVideoObject` already accepts null, which one of the returns gives.
- Test: download a video with translated audio playing, and an ordinary one, on each declared version.

**The comment-image logo moves when "remove watermark" is off.** `K/interaction/downloads/DownloadsPatch.kt:86-117`

- Failure: the hook stores its flag in the register holding the x position, then sets that register to 0. TikTok's logo is drawn at the left edge.
- Fix: use a free register for the flag and leave x alone, as Hushfeed does.
- Test: save a comment image with the setting off and compare it with an unpatched save.

**`patchVideoObject` does its full work on every read.** `J/download/DownloadsPatch.java:89`

- Failure: it builds, matches and sorts all candidates each time `Aweme.getVideo()` is called, often on the UI thread. This may cause dropped frames; it was not measured.
- Fix: remember videos already handled in a weak, identity-based set, keyed with the watermark setting.
- Test: trace the main thread while scrolling, before and after.

**Raising the version code reaches TikTok's own code.** `K/misc/update/PlayStoreUpdatePatch.kt:41`

- Failure: Hushfeed found that TikTok's security SDK, Shop, network library and crash reports read the raised value, and that Shop could show an error page.
- Fix: port `StockVersionCode` from `6c230633f`.
- Test: open Shop with this patch applied.

**Old Android versions can lose an existing sticker file.** `J/download/StickerGallerySaver.java:364, 391, 447`

- Failure: below Android 10, saving over an existing name replaces the file, and a failed save then deletes it.
- Fix: get the target from `MediaFileWriter.claim`.
- Test: on Android 9, save the same sticker twice and cut the network during the second save.

**Sticker downloads have no size or emptiness check.** `J/download/StickerGallerySaver.java:490, 499`

- Failure: an empty response is saved as a zero-byte file and reported as a success. A very large animated sticker is read wholly into memory. `J/download/AnimatedWebpMp4Converter.java:188` also has no limit on frame size, and its last drain waits forever if the encoder never signals the end.
- Fix: reject empty bodies, limit the size, and port Hushfeed's frame and texture limits. Add a deadline to the drain.
- Test: serve an empty body and an oversized WebP from a local proxy.

**Keep unsent misses messages unsent while the phone was offline.** `K/misc/inbox/KeepUnsentPatch.kt`

- Failure: a message sent and unsent before the phone reconnects arrives already unsent, and is not kept.
- Fix: port `3583f083b`.
- Test: put the phone in flight mode, send and unsend from another account, then reconnect.

**Spotify sign-in can end in the Play Store.**

- Failure: the Spotify app refuses a re-signed TikTok.
- Fix: port `227f92391`, which opens Spotify's web page.
- Test: connect Spotify with its app installed.

### Low

- `J/download/DownloadFilenameFormatter.java:169`: `while (true)` never ends if the template has `{index}`, the length cut removes the number, and the target exists. It looks only in TikTok's private staging folder, so this is very unlikely. For the same reason `{index}` is always 1 there. Fix: use `boundTemplatedName` and stop after a fixed number of tries. Test with a unit test on a long template.
- `K/interaction/downloads/DownloadsPatch.kt:240, 268, 295, 328, 380`: `removeInstructions(fieldIndex, 4)` assumes a field read, an append, "/Camera" and an append. That order holds in the matching methods on 48.0.2 and 48.3.2, but the other four versions were not checked, and a future version could lose the wrong code without an error. The path field at lines 200-206 is likewise the first String field read. Fix: check the shape and throw a `PatchException`, like Hushfeed's `checkCameraPathRun`. Test by applying to all six versions and saving to custom folders.
- `K/interaction/downloads/DownloadsPatch.kt:60`: the hook writes v0 without checking that the method has a local register. Fix: call `requireLocals`. Test by applying to all six versions.
- `J/download/StickerGallerySaver.java:212`: the User-Agent is fixed at "TikTok 47.2.41 Morphe". A server that checks it could refuse the download. Fix: use the installed version. Test by saving stickers on each version.
- `J/download/GridPicker.java:495`: `if (posts.isEmpty() || true) return;` turns off deleting picked posts, but the description in `K/interaction/downloads/AdvancedDownloadsPatch.kt:361` still offers it. Fix: correct the description and regenerate `patches-list.json` with it.
- `K/profile/LocalProfileAppearanceHooks.kt:854`: on 48.3.2 the badge hooks are left out without a message, though the version is declared. `K/promobanners/HideProfileShortcutsPatch.kt:91` also leaves out part of its work there, but prints a line. Fix: print in both and say so in the descriptions. Test by reading the patch log on 48.3.2.
- `K/misc/optimizer/OptimizerBytecodePatches.kt:38-39`: two constants name extension methods that do not exist. Nothing uses them, so they are harmless today. Fix: delete them.
- `J/settings/Settings.java`: many integer settings have no range, so an edited settings file can import any number. Fix: port Hushfeed's ranges. Test by importing a file with a negative value.
- Later Hushfeed fixes not ported, and not checked against czyeru's versions: `9be3bbfdb` (Save sound and Block creator on photo posts), `7702b35d1` and `da9b032e3` (wallet and Balance rows on the profile), `53ae0b487` (comment filter icon position).

## Reviewed, nothing found

- `AdvancedDownloadsPatch.kt`, `StoryShareSaveHooks.kt`, `StoryLongPressBridge.kt`, `FollowListExportHooks.kt`, and the downloads `Fingerprints.kt`.
- `GridPickHook.kt`, with one note: its `iget-object v0, p0` stops assembling if the method ever has more than 16 registers. That fails while patching, not on the phone.
- `Registers.kt`, and the other hooks with long parameters: PromoSkip, HideSeenVideos, ExactCounts, PlayerLayer and LiveRowOrder.
- `MediaFileWriter.java`, `MediaCache.java` and `DownloadDestination.java`: pending rows, name collisions, publish checks and closing cursors and streams. The missing start-up call is listed above.
- The bug fixed in `4129b16`, where hooks rewrote czyeru's own calls. A text search found 14 files that sweep all classes. Eleven mention an exclusion for czyeru's package. The other three (`AppAbIntBoundary.kt`, `LazyAbGate.kt`, `HushfeedLazyAbGate.kt`) sweep only to find TikTok classes.
- A text search for APIs above 23 found no unguarded use that D8 does not backport. Android lint was not run.
- 877 extension calls written in patches were compared with the Java methods. The only missing methods were the two unused constants above. Another 54 build the method name at patch time and could not be checked this way.

## Not covered

- Only the Keep unsent parameters, the `Aweme.getVideo` returns and the folder code were checked in dex, on 48.0.2 and 48.3.2. Other register numbers and instruction positions were not.
- The Java changes in the live, feed, share, comment, profile and privacy ports were read as a diff against Hushfeed, not line by line.
- SharedPreferences races were not looked for systematically.
