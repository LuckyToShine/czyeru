package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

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
                || SettingsStatus.refreshRateEnabled;
    }

    /** How many of these switches are on, for the menu row. */
    public static int countOn() {
        int on = 0;
        if (SettingsStatus.sdrPlaybackEnabled && Settings.PLAY_SDR.get()) on++;
        if (SettingsStatus.h264PlaybackEnabled && Settings.PREFER_H264.get()) on++;
        if (SettingsStatus.keepPulledSoundsEnabled && Settings.KEEP_PULLED_SOUNDS.get()) on++;
        if (SettingsStatus.originalAudioEnabled && Settings.ORIGINAL_AUDIO.get()) on++;
        if (SettingsStatus.refreshRateEnabled && Settings.UNCAP_REFRESH_RATE.get()) on++;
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
    }
}
