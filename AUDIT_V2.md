# Pre-v2.0 patch audit: TikTok and Cinevi

Date: 2026-12-25. Code state: v1.17.0 plus the uncommitted working tree. Other edits were in progress in the Downloads and Hushfeed-ported patches while this was written, so a line number may be off by a few lines.

This audit read the source. For some findings it also read the dex files of TikTok 48.0.2 and 48.3.2. No patch was built or applied, and nothing was run on a phone.

Paths are relative to `patches/src/main/kotlin/app/czyeru/patches/tiktok/` for Kotlin, `extensions/tiktok/src/main/java/app/czyeru/extension/tiktok/` for Java, and the repository root for everything else. Cinevi paths start with `cinevi/`.

## Summary

- 177 named patches in code: 173 TikTok and 4 Cinevi. `patches-list.json` has 172 and 3. The two missing are Follow diagnostics (a private value that cannot be loaded) and Redesign theme (untracked on purpose).
- Names, versions and defaults agree between the code and `patches-list.json` for all 175 listed patches.
- Of the 172 listed TikTok patches, 60 declare six versions (48.3.2, 48.1.3, 48.0.2, 47.6.3, 47.4.3, 47.2.41) and 112 declare three (48.3.2, 48.1.3, 48.0.2). 156 are on by default and 16 are off.
- 16 findings: 3 high, 8 medium, 5 low.
- The three high ones each leave a feature broken without telling the user: Hide CAPTCHA popups, Translate comments, and the loaded-activity search in Hide inbox items on 48.0.2.
- The last recorded patch run on 48.3.2 (2026-12-20) had 149 patches applied and 23 failed. Later commits say they fix those failures, but no later run is on disk. A new run is the most useful check before v2.0.
- Suggested drops: Follow diagnostics. The owner decided on 2026-12-25 to keep the three published Cinevi patches. Diagnostic tools should be dropped or labelled as a debug patch.

## Findings

| # | Severity | Patch | Where | Problem | Recommendation |
|---|---|---|---|---|---|
| 1 | High | Hide CAPTCHA popups | `captchapopup/HideCaptchaPopupsPatch.kt:79`, `featurecontrols/FeatureControls.java:31` | Also hides the puzzles that guard a follow, like or comment | Fixed, not tested on a device |
| 2 | High | Translate comments | `misc/translation/CommentTranslationPatch.kt:103` | Passes the wrong register, so Auto translate comments never sees the loaded comments | Fixed, not tested on a device |
| 3 | High | Hide inbox items | `inbox/InboxRenderedModels.java:121`, `inbox/InboxQueryOwners.java:29` | Search loaded activity uses names that do not exist in 48.0.2 | Fixed, not tested on a device |
| 4 | Medium | Show follow status | `profile/LocalProfileAppearanceHooks.kt:854` | Local badge and account warning switches show on 48.3.2 but do nothing | Fix |
| 5 | Medium | Hide profile shortcuts | `promobanners/HideProfileShortcutsPatch.kt:92` | Thoughts options are left out on 48.3.2, and the description does not say so | Fix the text |
| 6 | Medium | Remove creation tools | `misc/optimizer/ResourceOptimizerPatches.kt:322` | A 48.1.3 split bundle without the four libraries would be refused, though 48.1.3 is listed | Fix |
| 7 | Medium | 23 patches | table below | No record that they apply on 48.3.2 | Run again |
| 8 | Medium | 60 patches | `shared/compat/AppCompatibilities.kt:17` | The 47.x versions are declared but could not be checked | Verify or re-pin |
| 9 | Medium | Follow diagnostics | `misc/follow/FollowDiagnosticsPatch.kt:35` | Debug patch that nothing can load | Drop |
| 10 | Medium | Settings, documentation | `misc/settings/SettingsPatch.kt:48` and others | Version lists contradict each other | Fix |
| 11 | Medium | All Cinevi patches | `shared/Constants.kt:8` | Re-signing breaks playback and no document warns about it | Keep (owner, 2026-12-25) |
| 12 | Low | Diagnostic tools | `misc/settings/EnableOpenDebugPatch.kt:20` | Ships the feed observation probe | Drop or label |
| 13 | Low | Dead code | `misc/translation/Fingerprints.kt:9` and others | About 65 unused declarations and a disabled Lite branch | Drop |
| 14 | Low | All ported patches | `misc/inbox/InboxFilterPatch.kt:96` | Comments rely on tests that are not in this repository | Fix |
| 15 | Low | Three patches | `misc/telemetry/DisableTelemetryPatch.kt:130` and others | Optional hooks are skipped without a note | Fix |
| 16 | Low | Feature Gate Lab | `featuregatelab/FeatureGateLabRuntime.java:722` | Skips wrapper classes by 47.x names only | Fix or keep |

### 1. Hide CAPTCHA popups hides puzzles that guard an action

Fixed on 2026-12-25 in the working tree. See item 8 in `PATCH_NOTES.md`. The text below describes the code before the fix.

The comment at `captchapopup/CaptchaRequestRecorderPatch.kt:31` says both CAPTCHA patches depend on the request recorder, and that without it the gate would hide a puzzle raised over a follow. Only the risk control patch has that dependency (`captchapopup/BdTuringCaptchaPopupPatch.kt:45`). Hide CAPTCHA popups depends on the shared extension alone (`captchapopup/HideCaptchaPopupsPatch.kt:79`), and the check it calls (`featurecontrols/FeatureControls.java:31`) looks only at the setting, the login state and the account routes. With the switch on, a puzzle raised by a follow, like or comment is hidden too, so the action would fail with no visible reason.

The patch is on by default, but its switch is off (`settings/Settings.java:32`). Current Hushfeed uses the gate here. Port that version. The recorder itself is working code and should stay. Two helpers that came with the port are unused so far: `captchapopup/CaptchaMemberContracts.kt:113` and `captchapopup/CaptchaMemberContracts.kt:127`.

### 2. Translate comments passes a string where the comment list belongs

Fixed on 2026-12-25 in the working tree. See item 9 in `PATCH_NOTES.md`. The text below describes the code before the fix.

The hook finds the first use of `lazySplitItemsParseTask` and inserts a call with a fixed `v0` (`misc/translation/CommentTranslationPatch.kt:103`). At that point the comment list is in `v5` on both builds that could be read, and `v0` holds the text "duration_mainthread_response_process". This was read from `LX/0IXH;->LJJIIZ` in 48.0.2 and `LX/0vOS;->LJJIIZI` in 48.3.2.

The extension then looks for a field called `items` on that string, fails, and logs only at debug level (`translation/CommentBatchTranslator.java:79`). The Auto translate comments switch (`settings/preference/categories/CommentsPreferenceCategory.java:44`) therefore never receives a loaded batch.

The fix exists twice already. Comment tools reads the register from the instruction at the same hook point (`misc/commenttools/CommentToolsPatch.kt:416`), and current Hushfeed does the same in its own copy of this patch.

### 3. Loaded activity search cannot work on 48.0.2

Fixed on 2026-12-25 in the working tree. See item 10 in `PATCH_NOTES.md`. The text below describes the code before the fix.

Both files pick field and method names by version, and the last branch is meant for 48.0.2. Those names do not match the real 48.0.2 APK. Two separate dex readers gave the same result, and the dex files match the APK by CRC.

| Meaning | Name in the code | Name in 48.0.2 |
|---|---|---|
| differ | `LLLII` | `LLJZIJLIL` |
| config | `LLLIIIIL` | `LLLF` |
| primary stub | `LLJJJJLIIL` | `LLJJIJI` |
| extra stubs | `LLJJL` | `LLJJIJIIJIL` |
| stub models | `LLL` | `LLJZ` |
| primary stub getter | `LLLLILI` | `LLLLJ` |
| pager | `LLJLL` | `LLJJJJJIL` |
| fragment methods | `bZ`, `aZ` | neither exists |

The failure is caught and logged, so the app keeps running, but Search loaded activity (`settings/preference/categories/InboxPreferenceCategory.java:109`) does nothing. The rest of Hide inbox items does not use these names. Most of the correct 48.0.2 field names are the ones the code labels 48.1.3, so the labels may have been mixed up. Check a 48.1.3 APK before moving them. The names for 48.3.2 do match that build.

### 4. Show follow status skips the local appearance hooks on 48.3.2

`profile/LocalProfileAppearanceHooks.kt:854` returns early on 48.3.2 without printing a note. The settings rows depend only on the patch being present (`settings/preference/categories/InterfacePreferenceCategory.java:606`), so Local verified badge (`settings/preference/categories/InterfacePreferenceCategory.java:644`) and Hide your account warning (`settings/preference/categories/InterfacePreferenceCategory.java:648`) appear on the newest version and do nothing. Port the hooks, or hide the rows on that build and print a note.

When porting, note that the badge id in `profile/LocalProfileAppearanceHooks.kt:76` and `profile/LocalProfileAppearance.java:37` is wrong for 48.3.2. `0x7f01026f` is `icon_bitmap_blue_v_badge` in 48.0.2 and `icon_bitmap_big_moji_very_good_gray` in 48.3.2.

### 5. Hide profile shortcuts loses its Thoughts options on 48.3.2

The texts that locate these hooks are absent from the 48.3.2 dex files. The patch leaves out Hide thoughts on profiles (`promobanners/HideProfileShortcutsPatch.kt:92`) and Turn on Thoughts (`promobanners/HideProfileShortcutsPatch.kt:141`) and prints a line while patching. The description at `promobanners/HideProfileShortcutsPatch.kt:60` still offers both. Say in the description that they do not work on 48.3.2. 48.0.2 has the texts; 48.1.3 could not be checked.

### 6. Remove creation tools may refuse a 48.1.3 split bundle

A bundle that lacks all four libraries needs an empty profile. `bundleOf` ties an empty profile to 48.0.2 (`misc/optimizer/ResourceOptimizerPatches.kt:322`), and there is a separate one for 48.3.2 (`misc/optimizer/ResourceOptimizerPatches.kt:365`). There is none for 48.1.3, so the check at `misc/optimizer/VerifiedResourceStripper.kt:112` would stop the patch. No 48.1.3 bundle was available, so whether it lacks the libraries is unconfirmed. The patch is off by default and the failure is a clear refusal, not damage.

The reviewed hashes themselves are good where they could be tested: 40 files in the 48.0.2 universal APK and 14 in the 48.3.2 bundle all matched, with no unlisted file.

### 7. 23 patches have no successful run on 48.3.2

The run saved in `~/work/tiktok-48.3.2/result2.json` is the only complete one on disk. The patches marked "failed" in the full table did not apply. Commits from 2026-12-20 and 2026-12-21 say they fix them, and the version tables they added are present in the code, but that is not proof that they apply. Run the v1.17.0 bundle on 48.3.2 and keep the result file.

### 8. The 47.x versions are unchecked

60 patches declare 47.6.3, 47.4.3 and 47.2.41 through `shared/compat/AppCompatibilities.kt:20`. No APK of those builds, or of 48.1.3, is on this machine. Supporting them costs extra branches in many fingerprints. Either patch one APK of each build before v2.0, or re-pin the 60 patches to the 48.x list. Nothing read here shows that they are broken on 47.x.

### 9. Follow diagnostics cannot be loaded

`misc/follow/FollowDiagnosticsPatch.kt:35` declares the patch as `private val`, so it is not in the published list and nothing refers to it. It is debug logging that uses fixed registers and old obfuscated names. Drop the Kotlin file. Keep `FollowDiagnostics.java`, because `ghostmode/LocalLikes.java:130` and `ghostmode/LiveUnseen.java:146` use its helpers.

### 10. Version information contradicts itself

- `shared/compat/AppCompatibilities.kt:16` says "all five builds" and omits 48.3.2, while the list below it has six. `shared/compat/AppCompatibilities.kt:37` says 48.1.3 and 48.0.2 only, while its list has three.
- The Settings description (`misc/settings/SettingsPatch.kt:48`) omits 48.3.2 and 48.1.3. `PATCHES.md:192` repeats it.
- `.github/scripts/generate_patches_readme.py:71` takes the version list of an app from its first patch. The README and `PATCHES.md` therefore show three TikTok versions and hide the 47.x support of 60 patches.
- `TESTING.md:5` says 206 patches from v1.15.0, and `TESTING.md:13` omits 48.3.2.

### 11. Cinevi patches do not help while playback is broken

Earlier work on this app found that its server checks the original signing certificate, so any re-signed copy loses playback. That was not tested again here. Neither the README nor `PATCHES.md` mentions it, and the version entry is not marked experimental (`shared/Constants.kt:8`).

- Disable ads (`cinevi/DisableAdsPatch.kt:8`) is on by default and removes ads from an app that cannot play.
- Custom loading video (`cinevi/CustomLoadingVideoPatch.kt:44`) changes the loading screen of that same player.
- Purple theme (`cinevi/PurpleThemePatch.kt:27`) works on resources alone, so it probably still applies.
- Redesign theme (`cinevi/RedesignThemePatch.kt:32`) is marked as a prototype and not verified on a device. It changes the same accent colors as Purple theme, so the two conflict when both are selected. It should stay out of v2.0. A bundle built from this working tree would include it.

Drop the three published patches for v2.0, or keep them with a warning in the description and an experimental mark.

### 12. Diagnostic tools includes a probe

The patch (`misc/settings/EnableOpenDebugPatch.kt:15`) is off by default and pulls in the feed observation probe (`feedfilter/FeedObservationProbePatch.kt:54`). Five of the probe hooks are skipped silently when their fingerprint is missing, starting at `feedfilter/FeedObservationProbePatch.kt:60`. The classes they aim at exist in both builds. It is harmless while off, but it is a developer tool. Drop it from the public list or say "debug" in its name.

### 13. Dead code

About 65 declarations are never referenced. The largest groups:

- 25 translation fingerprints in `misc/translation/Fingerprints.kt:9` to `misc/translation/Fingerprints.kt:282`, some with class names from 47.x
- four suggestion widget fingerprints from `misc/inbox/InboxWidgetFingerprints.kt:20`
- the TikTok Lite branch behind `if (false)` at `interaction/ghostmode/GhostModePatch.kt:488`, with all of `interaction/ghostmode/LiteGhostMode.kt`
- an unused chain of gallery fingerprints from `interaction/downloads/Fingerprints.kt:116`
- single leftovers such as `misc/login/fixgoogle/Fingerprints.kt:17`, `misc/settings/Fingerprints.kt:97` and `privacy/SearchHistoryPatch.kt:31`

None of it affects a patched app. Remove it when the files are next edited.

### 14. Comments refer to tests that are not here

Comments in the ported patches say a hook is "held by" a test, for example `misc/inbox/InboxFilterPatch.kt:96` and `misc/theme/AccentColorPatch.kt:197`. The Kotlin code names 35 such tests, and this repository tracks no test files. The tests exist upstream and cover upstream's code. A reader could think the hooks are covered. Finding 3 shows the risk.

### 15. Optional hooks skipped without a note

These hooks do nothing when their fingerprint is missing, and patching prints nothing: `interaction/cleardisplay/RememberClearDisplayPatch.kt:22` (three log silencers), `misc/telemetry/DisableTelemetryPatch.kt:130` to `misc/telemetry/DisableTelemetryPatch.kt:203` (location upload and the Orbu logger), and `misc/settings/LegacySettingsEntryPatch.kt:31`. The location class is absent from both builds that were read, so that hook does nothing there. The two Orbu configuration classes and the members the hooks name are present in both. Add one line of output per skipped hook, as the inbox patch does.

### 16. Feature Gate Lab attributes callers by 47.x names

`featuregatelab/FeatureGateLabRuntime.java:722` and `featuregatelab/SettingsManagerObservationRecorder.java:120` skip TikTok's own wrapper classes by names from 47.2.41 and 47.4.3. On 48.x the lab may show a wrapper as the caller. The fallback version is also 47.2.41 (`featuregatelab/FeatureGateLabStore.java:27`). This affects only the information shown in the lab.

## Overlapping patches

No pair is a plain duplicate, but these share hooks or purpose and should be tested together. The code was not traced for every pair.

- Downloads and Advanced downloads
- Liked videos search V1 and V2 (V2 depends on V1)
- Hide CAPTCHA popups and Hide the risk control CAPTCHA (the second depends on the first)
- Stop video looping and Automatic video advance
- Disable long-press quick share, Disable long-press repost, and Long-press controls
- Feed filter, Hide AI content, Hide FYP unpersonalized slop videos and Hide already seen videos, which use the same feed hooks

## Checked and fine

- Every exact class name used by a TikTok patch exists in 48.0.2 and 48.3.2, except names handled by a version branch, optional hooks, and the unused fingerprints in finding 13.
- The settings icon id `0x7f010088` (`misc/settings/SettingsPatch.kt:416`) is `icon_2pt_settings_stroke` in both builds.
- The text view ids for Feed text sizes (`interaction/feedtext/FeedTextContracts.kt:43`) resolve to `desc`, `title` and `tv_post_time` in both builds.
- The color and style names used by AMOLED dark theme exist in both builds. Whether each one is the right surface was not checked.
- The constructor used by Remember clear display exists on the event class in both builds.

## What this audit could not prove

- Whether any patch works on a phone, or whether the current code applies to any APK. Building and running were out of scope.
- Anything specific to 48.1.3, 47.6.3, 47.4.3 or 47.2.41, because no APK of those builds was available.
- Whether each fingerprint matches exactly one method. Class names and texts were compared with the dex files, but full fingerprint matching was not simulated.
- Any claim about the Cinevi app. No Cinevi APK was read.
- Whether every patch is free of logic errors. "Keep" in the table means that this review found no reason to change it, not that it was tested. Finding 2 was invisible to the 2026-12-20 run, which reported that patch as applied.

## All patches

"Versions" is 6 for the full TikTok list and 3 for the 48.x list. "48.3.2 run" is the result recorded in finding 7. The number in the verdict points to a finding.

### TikTok

| Patch | File | Versions | Default | 48.3.2 run, 2026-12-20 | Verdict |
|---|---|---|---|---|---|
| Hide the risk control CAPTCHA | `captchapopup/BdTuringCaptchaPopupPatch.kt:35` | 3 | off | failed | keep, re-run (7) |
| Hide CAPTCHA popups | `captchapopup/HideCaptchaPopupsPatch.kt:74` | 6 | on | applied | fixed (1) |
| Feed filter | `feedfilter/FeedFilterPatch.kt:372` | 6 | on | failed | keep, re-run (7) |
| Hide AI content | `feedfilter/FeedFilterPatch.kt:452` | 6 | on | failed | keep, re-run (7) |
| Hide FYP unpersonalized slop videos | `feedfilter/FeedFilterPatch.kt:468` | 6 | on | failed | keep, re-run (7) |
| Disable screen capture detection | `interaction/antirecording/AntiRecordingPatch.kt:44` | 6 | on | applied | keep |
| Show author region | `interaction/authorregion/ShowAuthorRegionPatch.kt:58` | 3 | on | applied | keep |
| Force show Auto scroll | `interaction/autoscroll/ForceShowAutoScrollPatch.kt:21` | 6 | on | applied | keep |
| Keep playing in the background | `interaction/backgroundplay/BackgroundPlayPatch.kt:259` | 3 | on | applied | keep |
| Block author button | `interaction/blockauthor/BlockAuthorPatch.kt:81` | 6 | on | applied | keep |
| Block sound on sound pages | `interaction/blockauthor/SoundPageBlockPatch.kt:33` | 3 | on | applied | keep |
| Subtitle tools | `interaction/captions/SubtitleToolsPatch.kt:44` | 3 | on | failed | keep, re-run (7) |
| Remember clear display | `interaction/cleardisplay/RememberClearDisplayPatch.kt:13` | 6 | on | applied | keep |
| Confirm feed interactions | `interaction/confirmation/ConfirmInteractionsPatch.kt:206` | 3 | on | failed | keep, re-run (7) |
| Copy bio and IDs | `interaction/copyids/CopyIdsPatch.kt:195` | 6 | on | applied | keep |
| Advanced downloads | `interaction/downloads/AdvancedDownloadsPatch.kt:355` | 3 | on | failed | keep, re-run (7) |
| Downloads | `interaction/downloads/DownloadsPatch.kt:39` | 6 | on | applied | keep |
| Allow Duet and Stitch | `interaction/duetstitch/DuetStitchPatch.kt:93` | 3 | on | applied | keep |
| Show engagement rate | `interaction/engagement/ShowEngagementRatePatch.kt:371` | 3 | on | applied | keep |
| Show exact counts | `interaction/exactcounts/ExactCountsPatch.kt:88` | 6 | on | applied | keep |
| Already saved marks | `interaction/favorites/AlreadySavedPatch.kt:34` | 3 | on | applied | keep |
| Favorites search | `interaction/favorites/FavoritesSearchPatch.kt:19` | 3 | on | applied | keep |
| Keep the Favorites tab | `interaction/favorites/KeepFavoritesTabPatch.kt:94` | 6 | on | applied | keep |
| Ten quick-save collections | `interaction/favorites/QuickSaveTenPatch.kt:88` | 3 | on | applied | keep |
| Hide feed save button | `interaction/feedbookmark/HideFeedSaveButtonPatch.kt:42` | 6 | on | failed | keep, re-run (7) |
| Hide feed follow button | `interaction/feedfollowbutton/HideFeedFollowButtonPatch.kt:48` | 6 | on | applied | keep |
| Mute feed videos | `interaction/feedmute/FeedMutePatch.kt:345` | 3 | on | applied | keep |
| Feed text sizes | `interaction/feedtext/FeedTextSizePatch.kt:155` | 3 | on | failed | keep, re-run (7) |
| Hide feed LIVE button | `interaction/feedtoolbar/HideFeedLiveButtonPatch.kt:25` | 6 | on | applied | keep |
| Hide feed search button | `interaction/feedtoolbar/HideFeedSearchButtonPatch.kt:63` | 6 | on | applied | keep |
| Double-tap controls | `interaction/gesture/DoubleTapPatch.kt:109` | 6 | on | applied | keep |
| Long-press controls | `interaction/gesture/LongPressPatch.kt:185` | 3 | on | failed | keep, re-run (7) |
| Swipe-left controls | `interaction/gesture/SwipeLeftPatch.kt:83` | 3 | on | applied | keep |
| Ghost mode | `interaction/ghostmode/GhostModePatch.kt:474` | 3 | on | applied | keep |
| Turn off haptics | `interaction/haptics/TurnOffHapticsPatch.kt:82` | 3 | on | applied | keep |
| Always upload in HD | `interaction/hdupload/AlwaysUploadHdPatch.kt:83` | 3 | on | applied | keep |
| LIVE controls | `interaction/live/LiveControlsPatch.kt:2770` | 3 | on | failed | keep, re-run (7) |
| Automatic video advance | `interaction/looping/AutoAdvancePatch.kt:411` | 3 | on | failed | keep, re-run (7) |
| Stay on the video in full screen | `interaction/looping/FullScreenHoldPatch.kt:40` | 3 | on | applied | keep |
| Keep the next videos in full screen | `interaction/looping/FullScreenNextVideosPatch.kt:191` | 3 | on | applied | keep |
| Stop video looping | `interaction/looping/StopVideoLoopingPatch.kt:18` | 6 | on | applied | keep |
| Story controls | `interaction/looping/StoryControlsPatch.kt:78` | 3 | on | applied | keep |
| Not interested button | `interaction/notinterested/NotInterestedPatch.kt:32` | 6 | on | applied | keep |
| Custom offline videos limit | `interaction/offlinevideos/CustomOfflineVideosLimitPatch.kt:20` | 6 | on | applied | keep |
| Play original audio | `interaction/originalaudio/OriginalAudioPatch.kt:85` | 3 | on | applied | keep |
| Picture-in-picture | `interaction/pip/PictureInPicturePatch.kt:469` | 3 | on | applied | keep |
| Always show publish date | `interaction/publishdate/AlwaysShowPublishDatePatch.kt:26` | 6 | on | applied | keep |
| Prefer H.264 playback | `interaction/quality/H264PlaybackPatch.kt:77` | 3 | on | applied | keep |
| Playback quality | `interaction/quality/PlaybackQualityPatch.kt:32` | 3 | on | applied | keep |
| Play SDR instead of HDR | `interaction/quality/SdrPlaybackPatch.kt:54` | 3 | on | applied | keep |
| Disable long-press quick share | `interaction/quickactions/DisableLongPressQuickSharePatch.kt:26` | 6 | on | applied | keep |
| Disable long-press repost | `interaction/quickactions/DisableLongPressRepostPatch.kt:20` | 6 | on | applied | keep |
| Hide quick comment reactions | `interaction/quickactions/HideQuickCommentReactionsPatch.kt:21` | 6 | on | applied | keep |
| Resume videos after scrolling | `interaction/resume/ResumeVideoAfterScrollPatch.kt:27` | 6 | on | applied | keep |
| Stop search autoplay | `interaction/searchautoplay/StopSearchAutoplayPatch.kt:36` | 3 | on | applied | keep |
| Enable non-personalized search | `interaction/searchfeatures/SearchFeaturePatches.kt:46` | 6 | on | applied | keep |
| Enable Live search | `interaction/searchfeatures/SearchFeaturePatches.kt:70` | 6 | on | applied | keep |
| Hide search suggestions | `interaction/searchsuggestions/HideSearchSuggestionsPatch.kt:313` | 3 | on | applied | keep |
| Show seekbar | `interaction/seekbar/ShowSeekbarPatch.kt:18` | 6 | on | applied | keep |
| Show seekbar thumbnail | `interaction/seekbar/ShowSeekbarPatch.kt:56` | 6 | on | applied | keep |
| Hide already seen videos | `interaction/seen/HideSeenVideosPatch.kt:39` | 3 | on | failed | keep, re-run (7) |
| Skip content warnings | `interaction/sensitivewarnings/HideSensitiveWarningsPatch.kt:49` | 3 | on | applied | keep |
| Hide sound page buttons | `interaction/soundpage/HideSoundPageButtonsPatch.kt:29` | 3 | on | applied | keep |
| Keep pulled sounds | `interaction/soundrestore/KeepPulledSoundsPatch.kt:113` | 3 | on | applied | keep |
| Hold-and-slide 2x lock | `interaction/speed/LongPressSpeedLockPatch.kt:23` | 6 | on | applied | keep |
| Playback speed | `interaction/speed/PlaybackSpeedPatch.kt:21` | 6 | on | applied | keep |
| Use system font | `interaction/systemfont/SystemFontPatch.kt:86` | 3 | on | applied | keep |
| Smaller text sizes | `interaction/textsize/SmallerTextSizesPatch.kt:31` | 3 | on | applied | keep |
| Turn off screen transitions | `interaction/transitions/TurnOffScreenTransitionsPatch.kt:54` | 3 | on | applied | keep |
| UI scale | `interaction/uiscale/UiScalePatch.kt:34` | 3 | on | applied | keep |
| Fit the video to the screen | `interaction/videofit/VideoFitPatch.kt:89` | 3 | on | applied | keep |
| Remove avatar rings | `interaction/videooverlays/AvatarRingsPatch.kt:148` | 3 | on | applied | keep |
| Hide video overlays | `interaction/videooverlays/HideVideoOverlaysPatch.kt:58` | 3 | on | applied | keep |
| Change app name | `misc/branding/ChangeAppNamePatch.kt:23` | 3 | off | applied | keep |
| Custom launcher icon | `misc/branding/CustomLauncherIconPatch.kt:100` | 3 | off | applied | keep |
| Run beside the store app | `misc/branding/RunBesideStoreAppPatch.kt:194` | 3 | on | applied | keep |
| Keep the screen's brightness in the camera | `misc/camerabrightness/CameraBrightnessPatch.kt:218` | 3 | on | failed | keep, re-run (7) |
| Open the comments at full height | `misc/comment/CommentSheetHeightPatch.kt:172` | 3 | on | failed | keep, re-run (7) |
| Show commenter handle and region | `misc/comment/CommenterDetailsPatch.kt:94` | 3 | on | applied | keep |
| Copy comments without username | `misc/comment/CopyCommentsWithoutUsernamePatch.kt:43` | 6 | on | applied | keep |
| Lift text length limits | `misc/comment/LengthLimitsPatch.kt:116` | 3 | on | applied | keep |
| Load all saved stickers | `misc/comment/SavedStickersPatch.kt:92` | 3 | on | applied | keep |
| Create stickers | `misc/comment/StickerCreatorPatch.kt:466` | 3 | on | failed | keep, re-run (7) |
| Keep recent stickers | `misc/comment/StickerRecentsPatch.kt:326` | 3 | on | applied | keep |
| Comment send fix | `misc/commentpublish/CommentSendFixPatch.kt:81` | 3 | on | applied | keep |
| Comment sort controls | `misc/commentsort/CommentSortControlsPatch.kt:25` | 6 | on | applied | keep |
| Comment tools | `misc/commenttools/CommentToolsPatch.kt:187` | 6 | on | applied | keep |
| Hide comment popup ads | `misc/commenttools/HideCommentEggsPatch.kt:138` | 3 | on | applied | keep |
| Open external links directly | `misc/externalbrowser/OpenExternalLinksPatch.kt:23` | 6 | on | applied | keep |
| Favorites rate limit retry | `misc/favorites/FavoritesRetryPatch.kt:38` | 6 | on | applied | keep |
| Feature Gate Lab | `misc/featuregatelab/FeatureGateLabPatch.kt:83` | 6 | on | applied | keep |
| Foldable split comment view | `misc/foldable/ForceFoldableSplitViewPatch.kt:17` | 6 | on | applied | keep |
| Follow diagnostics | `misc/follow/FollowDiagnosticsPatch.kt:35` | 6 | not loadable | absent | drop (9) |
| Keep a streak going | `misc/inbox/AutoStreakPatch.kt:159` | 3 | on | applied | keep |
| Expand activity list | `misc/inbox/ExpandActivityListPatch.kt:38` | 6 | on | applied | keep |
| Group likes per comment | `misc/inbox/GroupActivityLikesPatch.kt:42` | 3 | on | applied | keep |
| Hide inbox stories | `misc/inbox/HideInboxStoriesPatch.kt:21` | 3 | on | applied | keep |
| Hide read receipts | `misc/inbox/HideReadReceiptsPatch.kt:60` | 3 | on | applied | keep |
| Inbox activity search | `misc/inbox/InboxActivitySearchPatch.kt:18` | 6 | on | applied | keep |
| Hide inbox items | `misc/inbox/InboxFilterPatch.kt:70` | 3 | on | failed | fixed (3) |
| Keep unsent messages | `misc/inbox/KeepUnsentPatch.kt:116` | 3 | on | applied | keep |
| Notification controls | `misc/inbox/NotificationControlsPatch.kt:125` | 3 | on | applied | keep |
| Split activity list | `misc/inbox/SplitActivityListPatch.kt:92` | 3 | on | applied | keep |
| Block suggested video notifications | `misc/inbox/SuggestedVideoPushBlockPatch.kt:122` | 3 | on | applied | keep |
| Keep the app language | `misc/language/KeepAppLanguagePatch.kt:130` | 3 | on | applied | keep |
| Liked videos search V1 | `misc/likes/LikedVideosSearchPatch.kt:27` | 6 | on | applied | keep |
| Liked videos search V2 | `misc/likes/LikedVideosServerSearchPatch.kt:29` | 6 | off | applied | keep |
| Disable login requirement | `misc/login/disablerequirement/DisableLoginRequirementPatch.kt:12` | 6 | on | applied | keep |
| Fix Google login | `misc/login/fixgoogle/FixGoogleLoginPatch.kt:12` | 6 | on | applied | keep |
| Skip passkey sign-in | `misc/login/passkey/SkipPasskeySignInPatch.kt:84` | 3 | on | applied | keep |
| Fix Spotify login | `misc/login/spotify/FixSpotifyLoginPatch.kt:36` | 3 | on | applied | keep |
| Feed tab navigation | `misc/navigation/FeedTabNavigationPatch.kt:16` | 6 | on | applied | keep |
| Skip the splash ad | `misc/optimizer/OptimizerBytecodePatches.kt:44` | 3 | on | applied | keep |
| Block P2P video relay | `misc/optimizer/ResourceOptimizerPatches.kt:17` | 3 | off | applied | keep |
| Remove content credential and card scanner assets | `misc/optimizer/ResourceOptimizerPatches.kt:50` | 3 | off | failed | keep, re-run (7) |
| Remove unused language packs | `misc/optimizer/ResourceOptimizerPatches.kt:92` | 3 | off | failed | keep, re-run (7) |
| Remove creation tools | `misc/optimizer/ResourceOptimizerPatches.kt:132` | 3 | off | failed | fix (6) |
| Remove LIVE extras | `misc/optimizer/ResourceOptimizerPatches.kt:159` | 3 | off | applied | keep |
| Remove voice tools | `misc/optimizer/ResourceOptimizerPatches.kt:182` | 3 | off | applied | keep |
| Collection picker search | `misc/playlists/ChooseCollectionSearchPatch.kt:16` | 6 | on | applied | keep |
| Custom collection covers | `misc/playlists/CollectionActionsPatches.kt:23` | 3 | on | applied | keep |
| Default collection | `misc/playlists/CollectionActionsPatches.kt:35` | 3 | on | applied | keep |
| Remove unavailable favorites | `misc/playlists/CollectionActionsPatches.kt:57` | 3 | on | applied | keep |
| Download a collection | `misc/playlists/CollectionActionsPatches.kt:69` | 3 | on | applied | keep |
| Collection card video count | `misc/playlists/CollectionCardCountPatch.kt:26` | 3 | on | applied | keep |
| Keep collections loaded | `misc/playlists/CollectionListPatch.kt:70` | 6 | on | applied | keep |
| Sort collections | `misc/playlists/CollectionListPatch.kt:89` | 6 | on | applied | keep |
| Sort collection videos | `misc/playlists/CollectionVideosPatch.kt:21` | 3 | on | applied | keep |
| Random collection video | `misc/playlists/CollectionVideosPatch.kt:76` | 3 | on | applied | keep |
| Collection videos search | `misc/playlists/CollectionVideosSearchPatch.kt:16` | 6 | on | applied | keep |
| Favorite playlists grid | `misc/playlists/FavoritePlaylistsPatch.kt:47` | 6 | on | applied | keep |
| Favorite playlists search V1 | `misc/playlists/FavoritePlaylistsPatch.kt:118` | 6 | on | applied | keep |
| Scan favorites | `misc/playlists/FavoritesLibraryPatch.kt:10` | 3 | on | applied | keep |
| Total saved count | `misc/playlists/FavoritesToolsPatches.kt:15` | 3 | on | applied | keep |
| Export your favorites | `misc/playlists/FavoritesToolsPatches.kt:34` | 3 | on | applied | keep |
| Find duplicates | `misc/playlists/FavoritesToolsPatches.kt:46` | 3 | on | applied | keep |
| Export a collection | `misc/playlists/FavoritesToolsPatches.kt:58` | 3 | on | applied | keep |
| Pin collections | `misc/playlists/PinCollectionsPatch.kt:10` | 3 | on | applied | keep |
| Block popups | `misc/popups/BlockPopupsPatch.kt:233` | 3 | on | applied | keep |
| Network proxy | `misc/proxy/NetworkProxyPatch.kt:124` | 3 | on | applied | keep |
| Keep the screen's refresh rate | `misc/refreshrate/RefreshRatePatch.kt:101` | 3 | on | applied | keep |
| Freeze TikTok's experiments | `misc/remoteconfig/FreezeRemoteConfigPatch.kt:63` | 3 | on | applied | keep |
| Diagnostic tools | `misc/settings/EnableOpenDebugPatch.kt:15` | 6 | off | applied | drop or label (12) |
| Settings | `misc/settings/SettingsPatch.kt:46` | 6 | on | applied | fix text (10) |
| Sanitize sharing links | `misc/share/SanitizeShareUrlsPatch.kt:15` | 6 | on | applied | keep |
| Share sheet modification | `misc/sharesheet/ShareSheetPatch.kt:13` | 6 | on | applied | keep |
| Hide the launcher shortcuts | `misc/shortcuts/HideLauncherShortcutsPatch.kt:121` | 3 | on | applied | keep |
| Region spoof | `misc/spoof/sim/SpoofSimPatch.kt:26` | 6 | on | applied | keep |
| Hide suggested accounts | `misc/suggestedaccounts/HideSuggestedAccountsPatch.kt:62` | 6 | on | applied | keep |
| Disable telemetry | `misc/telemetry/DisableTelemetryPatch.kt:78` | 3 | on | applied | keep |
| Accent color | `misc/theme/AccentColorPatch.kt:40` | 3 | off | applied | keep |
| AMOLED dark theme | `misc/theme/AmoledThemePatch.kt:23` | 3 | off | failed | keep, re-run (7) |
| Translate comments | `misc/translation/CommentTranslationPatch.kt:21` | 6 | on | applied | fixed (2) |
| Hide Play Store update offer | `misc/update/PlayStoreUpdatePatch.kt:20` | 3 | off | failed | keep, re-run (7) |
| Enable voice comments | `misc/voicecomments/EnableVoiceCommentsPatch.kt:13` | 6 | on | applied | keep |
| Account cleanup | `privacy/AccountCleanupPatch.kt:81` | 3 | on | applied | keep |
| Stop on-device AI profiling | `privacy/AiProfilingGovernorPatch.kt:23` | 3 | on | applied | keep |
| App lock | `privacy/AppLockPatch.kt:50` | 3 | on | applied | keep |
| In-app browser privacy guard | `privacy/BrowserPrivacyGuardPatch.kt:45` | 3 | on | applied | keep |
| Camera and microphone indicator | `privacy/CameraMicIndicatorPatch.kt:49` | 3 | on | applied | keep |
| Block contact list access | `privacy/ContactListBlockerPatch.kt:21` | 3 | on | applied | keep |
| Device privacy guard | `privacy/DevicePrivacyGuardPatch.kt:198` | 3 | on | applied | keep |
| Block installed app scanning | `privacy/InstalledAppsBlockerPatch.kt:21` | 3 | on | applied | keep |
| Location access governor | `privacy/LocationGovernorPatch.kt:28` | 3 | on | applied | keep |
| Resource and battery governor | `privacy/ResourceBatteryGovernorPatch.kt:24` | 3 | on | applied | keep |
| Stop saving search history | `privacy/SearchHistoryPatch.kt:73` | 3 | on | applied | keep |
| Look like the store app | `privacy/StoreIdentityPatch.kt:41` | 3 | off | applied | keep |
| Trust user certificates | `privacy/TrustUserCertificatesPatch.kt:29` | 3 | off | applied | keep |
| Stop recording watch history | `privacy/WatchHistoryPatch.kt:164` | 3 | on | applied | keep |
| Profile background | `profile/ProfileBackgroundPatch.kt:129` | 3 | on | applied | keep |
| Show follow status | `profile/ShowFollowStatusPatch.kt:80` | 3 | on | failed | fix (4) |
| Hide floating promotions | `promobanners/HideFloatingPromotionsPatch.kt:41` | 6 | on | applied | keep |
| Hide profile shortcuts | `promobanners/HideProfileShortcutsPatch.kt:58` | 3 | on | applied | fix text (5) |

### Cinevi

| Patch | File | Versions | Default | 48.3.2 run, 2026-12-20 | Verdict |
|---|---|---|---|---|---|
| Custom loading video | `CustomLoadingVideoPatch.kt:44` | 4.0.0 | off | n/a | drop or warn (11) |
| Disable ads | `DisableAdsPatch.kt:8` | 4.0.0 | on | n/a | drop or warn (11) |
| Purple theme | `PurpleThemePatch.kt:27` | 4.0.0 | off | n/a | drop or warn (11) |
| Redesign theme (prototype) | `RedesignThemePatch.kt:32` | 4.0.0 | off | n/a | do not ship (11) |

### Helper patches without a name

These are dependencies of the patches above and are not listed to users. All of them stay, except the feed observation probe if finding 12 is accepted.

| File | Declaration |
|---|---|
| `cinevi/CustomLoadingVideoPatch.kt:27` | private val customLoadingVideoHookPatch |
| `tiktok/captchapopup/CaptchaRequestRecorderPatch.kt:35` | internal val captchaRequestRecorderPatch |
| `tiktok/feedfilter/FeedFilterPatch.kt:35` | private val feedListHooksPatch |
| `tiktok/feedfilter/FeedObservationProbePatch.kt:54` | internal val feedObservationProbeHooksPatch |
| `tiktok/interaction/antirecording/AntiRecordingPatch.kt:52` | bytecodePatch { |
| `tiktok/interaction/authorregion/ShowAuthorRegionPatch.kt:42` | internal val authorRowPatch |
| `tiktok/interaction/blockauthor/BlockAuthorPatch.kt:38` | internal val sessionPlaybackBridgePatch |
| `tiktok/interaction/engagement/ShowEngagementRatePatch.kt:326` | internal val profileGridCountPatch |
| `tiktok/interaction/favorites/QuickSaveTenPatch.kt:78` | internal val quickSaveListHookPatch |
| `tiktok/interaction/gesture/PlayerLayerPatch.kt:154` | internal val playerLayerPatch |
| `tiktok/interaction/live/ScreenRecordManifest.kt:60` | internal val screenRecordManifestPatch |
| `tiktok/interaction/pip/PictureInPicturePatch.kt:462` | private val pictureInPictureManifestPatch |
| `tiktok/interaction/sharesheet/OwnedShareActionHooks.kt:466` | internal val ownedShareActionsPatch |
| `tiktok/misc/inbox/AutoStreakPatch.kt:119` | private val autoStreakManifestPatch |
| `tiktok/misc/inbox/SuggestedVideoPushBlockPatch.kt:98` | internal val notificationFilterPatch |
| `tiktok/misc/optimizer/C2paInitGuardPatch.kt:54` | internal val c2paInitGuardPatch |
| `tiktok/misc/optimizer/LiveGiftEffectOptimizerPatch.kt:45` | internal val liveGiftEffectOptimizerPatch |
| `tiktok/misc/optimizer/SpeechEngineGuardPatch.kt:116` | internal val speechEngineGuardPatch |
| `tiktok/misc/playlists/CollectionCardCountPatch.kt:13` | internal val collectionCardLabelPatch |
| `tiktok/misc/playlists/CollectionListPatch.kt:27` | internal val collectionListHookPatch |
| `tiktok/misc/playlists/CollectionVideosPatch.kt:58` | internal val collectionContentButtonsPatch |
| `tiktok/misc/playlists/FavoritePlaylistsPatch.kt:28` | private val favoritePlaylistsHooksPatch |
| `tiktok/misc/theme/AmoledComposeCards.kt:174` | internal fun amoledComposeCardsPatch(color: () -> String?) |
| `tiktok/misc/theme/AmoledInputBar.kt:87` | internal fun amoledInputBarPatch(color: () -> String?) |
| `tiktok/misc/theme/LynxTextAccent.kt:130` | internal fun lynxTextAccentPatch(active: () -> Boolean) |
| `tiktok/privacy/AccountCleanupPatch.kt:51` | internal val favoritesServicePatch |
| `tiktok/privacy/AccountCleanupPatch.kt:66` | internal val unavailableFavoritesServicePatch |
