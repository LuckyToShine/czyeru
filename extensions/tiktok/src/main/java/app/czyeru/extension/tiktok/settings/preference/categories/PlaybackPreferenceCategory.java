package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.os.Build;
import android.preference.PreferenceScreen;

import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;
import app.czyeru.extension.tiktok.settings.preference.NumberInputPreference;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.playback.PlaybackQuality;

/**
 * Playback settings of the patches ported from Hushfeed
 * (https://github.com/SysAdminDoc/hushfeed) at b05529fe9. Row texts are Hushfeed's.
 */
@SuppressWarnings("deprecation")
public final class PlaybackPreferenceCategory extends ConditionalPreferenceCategory {
    public PlaybackPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Playback");
    }

    /** Whether any of these patches is in this build. */
    public static boolean anyIncluded() {
        return SettingsStatus.sdrPlaybackEnabled
                || SettingsStatus.h264PlaybackEnabled
                || SettingsStatus.keepPulledSoundsEnabled
                || SettingsStatus.originalAudioEnabled
                || SettingsStatus.refreshRateEnabled
                || SettingsStatus.videoFitEnabled
                || SettingsStatus.feedMuteEnabled
                || SettingsStatus.autoAdvanceEnabled
                || SettingsStatus.backgroundPlayEnabled
                || SettingsStatus.fullScreenHoldEnabled
                || SettingsStatus.fullScreenNextVideosEnabled
                || SettingsStatus.playbackQualityEnabled
                || SettingsStatus.storyControlsEnabled;
    }

    /** How many of these switches are on, for the menu row. */
    public static int countOn() {
        int on = 0;
        if (SettingsStatus.sdrPlaybackEnabled && Settings.PLAY_SDR.get()) on++;
        if (SettingsStatus.h264PlaybackEnabled && Settings.PREFER_H264.get()) on++;
        if (SettingsStatus.keepPulledSoundsEnabled && Settings.KEEP_PULLED_SOUNDS.get()) on++;
        if (SettingsStatus.originalAudioEnabled && Settings.ORIGINAL_AUDIO.get()) on++;
        if (SettingsStatus.refreshRateEnabled && Settings.UNCAP_REFRESH_RATE.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.FIT_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.FILL_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.STRETCH_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.BLEND_VIDEO_TO_SCREEN.get()) on++;
        if (SettingsStatus.videoFitEnabled && Settings.KEEP_MIDDLE_VIDEO_TO_SCREEN.get()) on++;
        if ((SettingsStatus.feedMuteEnabled) && Settings.FEED_MUTE_BUTTON.get()) on++;
        if ((SettingsStatus.autoAdvanceEnabled) && Settings.AUTO_ADVANCE.get()) on++;
        if ((SettingsStatus.autoAdvanceEnabled) && Settings.AUTO_ADVANCE_HIDE_PANEL_ACTION.get()) on++;
        if ((SettingsStatus.autoAdvanceEnabled) && Settings.AUTO_ADVANCE_SEARCH.get()) on++;
        if ((SettingsStatus.backgroundPlayEnabled) && Settings.BACKGROUND_PLAY.get()) on++;
        if ((SettingsStatus.backgroundPlayEnabled) && Settings.BACKGROUND_REPLAY.get()) on++;
        if ((SettingsStatus.backgroundPlayEnabled) && Settings.BACKGROUND_PLAY_MENU.get()) on++;
        if ((SettingsStatus.fullScreenHoldEnabled) && Settings.FULL_SCREEN_HOLD.get()) on++;
        if ((SettingsStatus.fullScreenNextVideosEnabled) && Settings.FULL_SCREEN_NEXT_VIDEOS.get()) on++;
        if ((SettingsStatus.storyControlsEnabled) && Settings.STORY_LOOP.get()) on++;
        if ((SettingsStatus.storyControlsEnabled) && Settings.STORY_PHOTO_HOLD.get()) on++;
        return on;
    }

    @Override
    public boolean getSettingsStatus() {
        return anyIncluded();
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.sdrPlaybackEnabled) {
            addPreference(new TogglePreference(context, "Play SDR instead of HDR",
                    "HDR videos light the screen extra bright. This plays the standard (SDR) "
                            + "version instead, so the screen doesn't jump to full brightness. "
                            + "Videos with no standard version still play in HDR.",
                    Settings.PLAY_SDR));
        }
        if (SettingsStatus.h264PlaybackEnabled) {
            addPreference(new TogglePreference(context, "Prefer H.264 video",
                    "Picks the older H.264 video format when TikTok also offers a newer one "
                            + "(HEVC or ByteVC2). It helps phones that stutter or run hot. "
                            + "Videos without an H.264 version still play.",
                    Settings.PREFER_H264));
        }
        if (SettingsStatus.keepPulledSoundsEnabled) {
            addPreference(new TogglePreference(context, "Play sounds TikTok pulled",
                    "Play the audio on videos TikTok silenced because their sound was pulled for "
                            + "copyright or in your region. TikTok may still say the sound isn't "
                            + "available.",
                    Settings.KEEP_PULLED_SOUNDS));
        }
        if (SettingsStatus.originalAudioEnabled) {
            addPreference(new TogglePreference(context, "Play original audio",
                    "Play videos and mini dramas in their own language instead of TikTok's AI dub "
                            + "in your app language. Captions and translations stay as they are.",
                    Settings.ORIGINAL_AUDIO));
        }
        if (SettingsStatus.refreshRateEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep the screen's refresh rate",
                    "Stops TikTok from slowing your screen to match each video's frame rate. On "
                            + "a 90 or 120 Hz phone, that request makes the whole app, "
                            + "scrolling too, run slower.",
                    Settings.UNCAP_REFRESH_RATE
            ));
        }
        if (SettingsStatus.videoFitEnabled) {
            TogglePreference fit = new TogglePreference(context, "Fit the video to the screen",
                    "Show the whole video instead of cropping it to the window. Nothing changes "
                            + "on a tall phone, where it already fits. On a folding phone opened "
                            + "up, a squarer screen or a split view the sides or the ends stop "
                            + "being cut off. Photo slideshows get the same treatment on a squarer screen.",
                    Settings.FIT_VIDEO_TO_SCREEN);
            TogglePreference fill = new TogglePreference(context, "Fill the screen with the video",
                    "Crop the video until it covers the whole window. On a tall phone the black "
                            + "strip TikTok leaves under a video goes and so does a little of each side.",
                    Settings.FILL_VIDEO_TO_SCREEN);
            TogglePreference stretch = new TogglePreference(context, "Stretch the video to the screen",
                    "Cover the whole window without cropping anything. The video gets a little "
                            + "taller or wider to do it. A video far from the screen's shape keeps "
                            + "TikTok's size.",
                    Settings.STRETCH_VIDEO_TO_SCREEN);
            TogglePreference blend = new TogglePreference(context, "Crop and stretch to fill the screen",
                    "Cover the whole window with half the crop of Fill and half the stretch of "
                            + "Stretch, so neither is easy to spot. A video far from the screen's "
                            + "shape keeps TikTok's size.",
                    Settings.BLEND_VIDEO_TO_SCREEN);
            // Drawn with a shader Android 13 brought in (#421). Below that it would only crop
            // and stretch like the row above, so it isn't offered.
            TogglePreference middle = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? new TogglePreference(context, "Keep the middle unstretched",
                    "Cover the whole window and keep the middle of the video at its own shape. "
                            + "A little comes off the sides, and only the top and bottom are "
                            + "stretched. A video far from the screen's shape keeps TikTok's size.",
                    Settings.KEEP_MIDDLE_VIDEO_TO_SCREEN)
                    : null;
            // One at a time: each sizes the video its own way, so turning one on turns the rest off.
            TogglePreference[] rows = middle == null
                    ? new TogglePreference[]{fit, fill, stretch, blend}
                    : new TogglePreference[]{fit, fill, stretch, blend, middle};
            BooleanSetting[] switches = {Settings.FIT_VIDEO_TO_SCREEN, Settings.FILL_VIDEO_TO_SCREEN,
                    Settings.STRETCH_VIDEO_TO_SCREEN, Settings.BLEND_VIDEO_TO_SCREEN,
                    Settings.KEEP_MIDDLE_VIDEO_TO_SCREEN};
            for (int index = 0; index < rows.length; index++) {
                int chosen = index;
                rows[index].setOnPreferenceChangeListener((preference, value) -> {
                    if (Boolean.TRUE.equals(value)) {
                        // Every other switch, the one not offered below Android 13 included, so
                        // a backup that carried it can't take over once this goes off again.
                        for (int other = 0; other < switches.length; other++) {
                            if (other == chosen) continue;
                            switches[other].save(false);
                            if (other < rows.length) rows[other].setChecked(false);
                        }
                    }
                    return true;
                });
            }
            addPreference(fit);
            // #345: Fit for a folding phone's opened screen, Fill for its tall front one.
            addPreference(new TogglePreference(context, "Fill a tall screen instead",
                    "With the switch above on, the video is cropped to fill a tall screen like a "
                            + "folding phone's front screen. A squarer one, like the big screen "
                            + "opened up, still shows the whole video.",
                    Settings.FIT_FILLS_TALL_SCREEN));
            addPreference(fill);
            // #505: Fill leaves wide and square videos whole (#394); this crops them too.
            addPreference(new TogglePreference(context, "Fill wide videos too",
                    "With the switch above on, landscape and square videos are cropped to cover "
                            + "the screen too, so only their middle shows. Off, they stay whole.",
                    Settings.FILL_WIDE_VIDEOS));
            addPreference(stretch);
            addPreference(blend);
            if (middle != null) addPreference(middle);
        }

        if (SettingsStatus.feedMuteEnabled) {
            addPreference(new TogglePreference(context, "Show the mute button on videos",
                    "Add a button beside the block control that turns the feed's sound off and on.",
                    Settings.FEED_MUTE_BUTTON));
        }
        if (SettingsStatus.autoAdvanceEnabled || SettingsStatus.backgroundPlayEnabled || SettingsStatus.fullScreenHoldEnabled || SettingsStatus.fullScreenNextVideosEnabled || SettingsStatus.playbackQualityEnabled || SettingsStatus.storyControlsEnabled) {
            addPreference(group(context, "Playing and advancing"));
        }

        if (SettingsStatus.autoAdvanceEnabled) {
            addPreference(new TogglePreference(context, "Auto-advance videos",
                    "Move to the next video when the current one ends. Pauses, open dialogs and "
                            + "screen-time holds stop it. Restart TikTok to apply this.",
                    Settings.AUTO_ADVANCE));
            addPreference(new NumberInputPreference(context, "Auto-advance session limit",
                    "Zero means no limit. Counts the videos it advanced past for you, "
                            + "not the ones you swiped yourself, and starts again when the feed "
                            + "is rebuilt or you change this number.",
                    Settings.AUTO_ADVANCE_LIMIT, 0, 1000));
            addPreference(new TogglePreference(context, "Hide TikTok's Auto scroll button",
                    "Takes TikTok's own Auto scroll action out of the video panel and the Auto "
                            + "scroll label off the top of videos. Tablets and unfolded foldables "
                            + "also lose the Auto scroll switch beside videos. Works with "
                            + "Auto-advance off too.",
                    Settings.AUTO_ADVANCE_HIDE_PANEL_ACTION));
            addPreference(new TogglePreference(context, "Auto-advance in search results",
                    "Also turns on TikTok's own Auto scroll for videos opened from search. "
                            + "Restart TikTok to apply this.",
                    Settings.AUTO_ADVANCE_SEARCH));
        }
        if (SettingsStatus.backgroundPlayEnabled) {
            addPreference(new TogglePreference(context, "Keep playing in the background",
                    "The video you're watching keeps playing to its end after you leave "
                            + "TikTok or turn the screen off, with TikTok's own media notification "
                            + "to pause it. TikTok's background play switch stays on while this is "
                            + "on. Restart TikTok to apply this.",
                    Settings.BACKGROUND_PLAY));
            addPreference(new TogglePreference(context, "Replay in the background",
                    "When a video ends while TikTok plays in the background, it starts over "
                            + "instead of waiting for you to press Play in the notification. A "
                            + "call or another app's sound still pauses it.",
                    Settings.BACKGROUND_REPLAY));
            addPreference(new TogglePreference(context, "Background play in the long-press menu",
                    "Adds TikTok's own background play row to the long-press menu, so you pick it "
                            + "for one video and other videos stop as usual. Has no effect while "
                            + "Keep playing in the background is on. Restart TikTok to apply this.",
                    Settings.BACKGROUND_PLAY_MENU));
        }
        if (SettingsStatus.fullScreenHoldEnabled) {
            addPreference(new TogglePreference(context, "Stay on the video in full screen",
                    "When a video ends in full screen, stay on it instead of moving to the next "
                            + "one. Swiping still moves on.",
                    Settings.FULL_SCREEN_HOLD));
        }
        if (SettingsStatus.fullScreenNextVideosEnabled) {
            addPreference(new TogglePreference(context, "Keep the next videos in full screen",
                    "Full screen opens with just your video on most pages, so there's nothing to "
                            + "swipe to. This brings the videos after it along.",
                    Settings.FULL_SCREEN_NEXT_VIDEOS));
        }
        if (SettingsStatus.playbackQualityEnabled) {
            addPreference(new ChoicePreference(context, "Video playback quality", Settings.PLAYBACK_QUALITY,
                    new String[]{"Automatic", "Highest", "Lowest", "1080p", "720p", "540p", "480p", "360p"},
                    new String[]{"auto", "highest", "lowest", "1080", "720", "540", "480", "360"}));
            addPreference(new ChoicePreference(context, "On mobile data", Settings.PLAYBACK_QUALITY_METERED,
                    new String[]{"No limit", "Highest", "Lowest", "1080p", "720p", "540p", "480p", "360p"},
                    new String[]{"off", "highest", "lowest", "1080", "720", "540", "480", "360"}));
            String[] limits = PlaybackQuality.BITRATE_LIMITS;
            String[] limitLabels = new String[limits.length];
            limitLabels[0] = "No limit";
            // 1.5 Mb/s (#533) reads with the decimal mark of the language the settings show.
            java.text.NumberFormat rate = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault());
            for (int i = 1; i < limits.length; i++) {
                limitLabels[i] = L10n.f(context, "%1$s Mb/s", rate.format(new java.math.BigDecimal(limits[i])));
            }
            addPreference(new ChoicePreference(context, "Video bitrate limit (a heavier video plays a lighter version)",
                    Settings.PLAYBACK_BITRATE_LIMIT, limitLabels, limits));
        }
        if (SettingsStatus.storyControlsEnabled) {
            addPreference(new TogglePreference(context, "Loop a story",
                    "Replay a story from the start when it ends instead of moving to the next one. "
                            + "Tap or swipe to move on.",
                    Settings.STORY_LOOP));
            addPreference(new TogglePreference(context, "Hold a photo story",
                    "Keep a photo story on screen until you tap or swipe, instead of moving on "
                            + "after a few seconds.",
                    Settings.STORY_PHOTO_HOLD));
        }
    }
}
