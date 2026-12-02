/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.czyeru.extension.tiktok.settings.preference.NumberInputPreference;
import app.czyeru.extension.tiktok.settings.preference.ChoicePreference;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.feed.FeedTextSize;
import app.czyeru.extension.tiktok.font.UiScale;
import app.czyeru.extension.tiktok.settings.Settings;
import app.czyeru.extension.tiktok.settings.SettingsStatus;
import app.czyeru.extension.tiktok.settings.preference.TogglePreference;

@SuppressWarnings("deprecation")
public final class InterfacePreferenceCategory extends ConditionalPreferenceCategory {
    public InterfacePreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Interface");
    }

    @Override
    public boolean getSettingsStatus() {
        return SettingsStatus.captchaPopupSuppressionEnabled
                || SettingsStatus.promotionalBannersEnabled
                || SettingsStatus.hideFeedFollowButtonEnabled
                || SettingsStatus.hideFeedSaveButtonEnabled
                || SettingsStatus.hideFeedLiveButtonEnabled
                || SettingsStatus.hideFeedSearchButtonEnabled
                || SettingsStatus.alwaysShowPublishDateEnabled
                || SettingsStatus.feedTextSizeEnabled
                || SettingsStatus.uiScaleEnabled;
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.hideFeedFollowButtonEnabled
                || SettingsStatus.hideFeedSaveButtonEnabled
                || SettingsStatus.hideFeedLiveButtonEnabled
                || SettingsStatus.hideFeedSearchButtonEnabled) {
            addPreference(group(context, "Feed controls"));
        }
        if (SettingsStatus.hideFeedFollowButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed follow button",
                    "Hide the + follow button below creator avatars in video feeds. Requires restart.",
                    Settings.HIDE_FEED_FOLLOW_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedSaveButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed save button",
                    "Hide the save/favourites button from the video feed interaction rail. Requires restart.",
                    Settings.HIDE_FEED_SAVE_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedLiveButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed LIVE button",
                    "Hide the LIVE button at the top left of video feeds. Requires restart.",
                    Settings.HIDE_FEED_LIVE_BUTTON
            ));
        }
        if (SettingsStatus.hideFeedSearchButtonEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide feed search button",
                    "Hide the search button at the top right of video feeds. Requires restart.",
                    Settings.HIDE_FEED_SEARCH_BUTTON
            ));
        }

        if (SettingsStatus.promotionalBannersEnabled
                || SettingsStatus.captchaPopupSuppressionEnabled) {
            addPreference(group(context, "Promotions and dialogs"));
        }
        if (SettingsStatus.promotionalBannersEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide floating promotions",
                    "Hide floating promotion badges, coins, and timer banners on the homepage.",
                    Settings.HIDE_HOMEPAGE_COIN
            ));
        }
        if (SettingsStatus.captchaPopupSuppressionEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Hide CAPTCHA popups",
                    "Hide browsing and LIVE puzzle dialogs. Login and account verification remain available.",
                    Settings.HIDE_CAPTCHA_POPUPS
            ));
        }

        if (SettingsStatus.alwaysShowPublishDateEnabled) {
            addPreference(group(context, "Video information"));
            addPreference(new TogglePreference(
                    context,
                    "Always show publish date",
                    "Always show the publish date in video author information. Requires restart.",
                    Settings.ALWAYS_SHOW_PUBLISH_DATE
            ));
        }
        if (SettingsStatus.feedTextSizeEnabled || SettingsStatus.uiScaleEnabled) {
            addPreference(group(context, "Text and interface size"));
        }
        if (SettingsStatus.feedTextSizeEnabled) {
            addPreference(new NumberInputPreference(context, "Description text size",
                    L10n.f(context, "Use 0 for TikTok's size, or %1$d to %2$d. Sizes the description below the author's name and keeps Android's font scaling.",
                            FeedTextSize.MIN_TEXT_SIZE, FeedTextSize.MAX_TEXT_SIZE),
                    Settings.FEED_DESCRIPTION_TEXT_SIZE, 0, FeedTextSize.MAX_TEXT_SIZE));
            addPreference(new NumberInputPreference(context, "Author text size",
                    L10n.f(context, "Use 0 for TikTok's size, or %1$d to %2$d. Sizes the author's name and the post date next to it, and keeps Android's font scaling.",
                            FeedTextSize.MIN_TEXT_SIZE, FeedTextSize.MAX_TEXT_SIZE),
                    Settings.FEED_AUTHOR_TEXT_SIZE, 0, FeedTextSize.MAX_TEXT_SIZE));
            addPreference(new ChoicePreference(context, "Video text color", Settings.FEED_TEXT_COLOR,
                    new String[]{"TikTok's color", "White", "Light gray", "Gray", "Black", "Yellow"},
                    new String[]{"off", "white", "light_gray", "gray", "black", "yellow"}));
            addPreference(new ChoicePreference(context, "Backdrop behind video text", Settings.FEED_TEXT_BACKDROP,
                    new String[]{"None", "Black", "Dark gray", "Gray", "White"},
                    new String[]{"off", "black", "dark_gray", "gray", "white"}));
        }
        if (SettingsStatus.uiScaleEnabled) {
            addPreference(new NumberInputPreference(context,
                    "UI size",
                    "Makes TikTok's whole interface smaller, text and buttons alike, so more fits "
                            + "on screen. 100 leaves it as it is, 50 is the smallest. Restart TikTok to see the change.",
                    Settings.UI_SCALE_PERCENT, UiScale.MIN_PERCENT, 100));
        }
    }
}
