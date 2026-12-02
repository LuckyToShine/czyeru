package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.os.Build;
import android.preference.PreferenceScreen;

import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;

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
                || SettingsStatus.feedMuteEnabled;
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
    }
}
