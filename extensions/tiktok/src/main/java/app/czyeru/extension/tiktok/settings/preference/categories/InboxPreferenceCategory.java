package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;

/**
 * Inbox settings of the patches ported from Hushfeed
 * (https://github.com/SysAdminDoc/hushfeed) at b05529fe9. Row texts are Hushfeed's.
 */
@SuppressWarnings("deprecation")
public final class InboxPreferenceCategory extends ConditionalPreferenceCategory {
    public InboxPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Inbox");
    }

    /** Whether any of these patches is in this build. */
    public static boolean anyIncluded() {
        return SettingsStatus.hideReadReceiptsEnabled
                || SettingsStatus.suggestedVideoPushBlockEnabled
                || SettingsStatus.bundleActivityLikesEnabled
                || SettingsStatus.splitActivityListEnabled;
    }

    /** How many of these switches are on, for the menu row. */
    public static int countOn() {
        int on = 0;
        if (SettingsStatus.hideReadReceiptsEnabled && Settings.HIDE_READ_RECEIPTS.get()) on++;
        if (SettingsStatus.suggestedVideoPushBlockEnabled && Settings.BLOCK_SUGGESTED_VIDEO_NOTIFICATIONS.get()) on++;
        if ((SettingsStatus.bundleActivityLikesEnabled) && Settings.BUNDLE_ACTIVITY_LIKES.get()) on++;
        if ((SettingsStatus.splitActivityListEnabled) && Settings.SPLIT_ACTIVITY_LIST.get()) on++;
        return on;
    }

    @Override
    public boolean getSettingsStatus() {
        return anyIncluded();
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.hideReadReceiptsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide read receipts",
                    "Stops TikTok telling people you've read their messages. Your own unread badges still clear "
                            + "as usual.",
                    Settings.HIDE_READ_RECEIPTS
            ));
        }
        if (SettingsStatus.suggestedVideoPushBlockEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Block suggested video notifications",
                    "Stop the notifications TikTok sends about popular videos it picked for you. "
                            + "Messages, comments, likes, follows and videos from accounts you "
                            + "follow still come through.",
                    Settings.BLOCK_SUGGESTED_VIDEO_NOTIFICATIONS
            ));
        }

        if (SettingsStatus.bundleActivityLikesEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Group likes per comment",
                    "Show one row for each comment or video people liked, with everyone who "
                            + "liked it counted, instead of a new row for every few likes. Applies "
                            + "the next time the Likes list loads.",
                    Settings.BUNDLE_ACTIVITY_LIKES
            ));
        }
        if (SettingsStatus.splitActivityListEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Split the Activity page",
                    "Show your newest comments at the top of the Activity page and likes below, "
                            + "each scrolling on its own. The bar between them swaps the two lists or "
                            + "hides the lower one until you bring it back. Picking another list from "
                            + "Activity still shows just that list. Applies the next time the page opens.",
                    Settings.SPLIT_ACTIVITY_LIST
            ));
        }
    }
}
