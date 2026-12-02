/*
 * Forked from:
 * https://github.com/ReVanced/revanced-patches/blob/377d4e15016296b45d809697f7f69bce74badd3a/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/Settings.java
 */

package app.czyeru.extension.tiktok.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;

import app.czyeru.extension.shared.settings.BaseSettings;
import app.czyeru.extension.shared.settings.BooleanSetting;
import app.czyeru.extension.shared.settings.FloatSetting;
import app.czyeru.extension.shared.settings.IntegerSetting;
import app.czyeru.extension.shared.settings.Setting;
import app.czyeru.extension.shared.settings.StringSetting;
import app.czyeru.extension.tiktok.navigation.BottomNavigationTabOptions;
import app.czyeru.extension.tiktok.navigation.NavigationTabOptions;
import app.czyeru.extension.tiktok.sharesheet.ShareChannelOptions;
import app.czyeru.extension.tiktok.interaction.GestureActions;
import app.czyeru.extension.tiktok.sharesheet.VideoActionOptions;

public class Settings extends BaseSettings {
    public static final BooleanSetting REMOVE_ADS = new BooleanSetting("remove_ads", TRUE, true);
    public static final BooleanSetting HIDE_LIVE = new BooleanSetting("hide_live", TRUE, true);
    public static final BooleanSetting HIDE_SHOP = new BooleanSetting("hide_shop", TRUE, true);
    public static final BooleanSetting HIDE_STORY = new BooleanSetting("hide_story", FALSE, true);
    public static final BooleanSetting HIDE_IMAGE = new BooleanSetting("hide_image", FALSE, true);
    public static final BooleanSetting HIDE_AI_CONTENT = new BooleanSetting("hide_ai_content", FALSE);
    public static final BooleanSetting HIDE_ALTERNATE_FOR_YOU_BATCHES =
            new BooleanSetting("hide_alternate_for_you_batches", FALSE);
    public static final BooleanSetting HIDE_CAPTCHA_POPUPS = new BooleanSetting("hide_captcha_popups", FALSE, true);
    public static final BooleanSetting HIDE_HOMEPAGE_COIN = new BooleanSetting("hide_homepage_coin", TRUE, true);
    public static final StringSetting MIN_MAX_VIEWS = new StringSetting("min_max_views", "0-" + Long.MAX_VALUE, true);
    public static final StringSetting MIN_MAX_LIKES = new StringSetting("min_max_likes", "0-" + Long.MAX_VALUE, true);
    public static final BooleanSetting FILTER_OFFLINE_FALLBACK_VIDEOS = new BooleanSetting(
            "filter_cached_offline_videos",
            TRUE,
            true
    );
    public static final BooleanSetting FEED_NAVIGATION = new BooleanSetting("feed_navigation", FALSE, true);
    public static final StringSetting FEED_NAVIGATION_TABS = new StringSetting(
            "feed_navigation_tabs",
            NavigationTabOptions.defaultEnabledKeys(),
            true,
            Setting.parent(FEED_NAVIGATION)
    );
    public static final BooleanSetting FEED_NAVIGATION_BLOCK_NEW_TABS = new BooleanSetting(
            "feed_navigation_block_new_tabs",
            FALSE,
            true,
            Setting.parent(FEED_NAVIGATION)
    );
    public static final StringSetting FEED_NAVIGATION_OBSERVED_TABS = new StringSetting(
            "feed_navigation_observed_tabs",
            NavigationTabOptions.HOT,
            false,
            false
    );
    public static final BooleanSetting BOTTOM_NAVIGATION = new BooleanSetting("bottom_navigation", FALSE, true);
    public static final StringSetting BOTTOM_NAVIGATION_TABS = new StringSetting(
            "bottom_navigation_tabs",
            BottomNavigationTabOptions.defaultEnabledKeys(),
            true,
            Setting.parent(BOTTOM_NAVIGATION)
    );
    public static final BooleanSetting BOTTOM_NAVIGATION_BLOCK_NEW_TABS = new BooleanSetting(
            "bottom_navigation_block_new_tabs",
            FALSE,
            true,
            Setting.parent(BOTTOM_NAVIGATION)
    );
    public static final StringSetting BOTTOM_NAVIGATION_OBSERVED_TABS = new StringSetting(
            "bottom_navigation_observed_tabs",
            BottomNavigationTabOptions.HOME,
            false,
            false
    );
    public static final BooleanSetting HIDE_TAKO_AI = new BooleanSetting("hide_tako_ai", FALSE, true);
    public static final BooleanSetting COMMENT_BATCH_TRANSLATION = new BooleanSetting("comment_batch_translation", FALSE);
    public static final StringSetting COMMENT_TRANSLATION_EXCLUDED_LANGUAGES = new StringSetting("comment_translation_excluded_languages", "");
    public static final BooleanSetting HIDE_COMMENT_QUICK_REACTIONS =
            new BooleanSetting("hide_comment_quick_reactions", FALSE);
    public static final BooleanSetting HIDE_FEED_FOLLOW_BUTTON =
            new BooleanSetting("hide_feed_follow_button", FALSE, true);
    public static final BooleanSetting HIDE_FEED_SAVE_BUTTON =
            new BooleanSetting("hide_feed_save_button", FALSE, true);
    public static final BooleanSetting HIDE_FEED_LIVE_BUTTON =
            new BooleanSetting("hide_feed_live_button", FALSE, true);
    public static final BooleanSetting HIDE_FEED_SEARCH_BUTTON =
            new BooleanSetting("hide_feed_search_button", FALSE, true);
    public static final BooleanSetting HIDE_SUGGESTED_ACCOUNTS =
            new BooleanSetting("hide_suggested_accounts", TRUE, true);
    public static final StringSetting DOWNLOAD_PATH = new StringSetting("down_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_VIDEO_PATH = new StringSetting("download_video_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_PHOTO_PATH = new StringSetting("download_photo_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_STICKER_PATH = new StringSetting("download_sticker_path", "DCIM/TikTok");
    public static final StringSetting DOWNLOAD_VIDEO_QUALITY = new StringSetting("download_video_quality", "high");
    private static final BooleanSetting DOWNLOAD_PATHS_MIGRATED = new BooleanSetting(
            "download_paths_migrated",
            FALSE,
            false,
            false
    );
    public static final StringSetting DOWNLOAD_VIDEO_FILENAME_TEMPLATE = new StringSetting(
            "download_video_filename_template",
            "{creator}_{date}_{video_id}"
    );
    public static final StringSetting DOWNLOAD_PHOTO_FILENAME_TEMPLATE = new StringSetting(
            "download_photo_filename_template",
            "{creator}_{date}_{video_id}_{index}"
    );
    public static final StringSetting DOWNLOAD_COMMENT_MEDIA_FILENAME_TEMPLATE = new StringSetting(
            "download_comment_media_filename_template",
            "comment_{date}_{media_id}"
    );
    public static final BooleanSetting DOWNLOAD_WATERMARK = new BooleanSetting("down_watermark", TRUE);
    public static final BooleanSetting CUSTOM_OFFLINE_VIDEOS = new BooleanSetting("custom_offline_videos", FALSE, true);
    public static final IntegerSetting CUSTOM_OFFLINE_VIDEO_LIMIT = new IntegerSetting(
            "custom_offline_video_limit",
            500,
            true,
            Setting.parent(CUSTOM_OFFLINE_VIDEOS)
    );
    public static final BooleanSetting SHOW_SEEKBAR = new BooleanSetting("show_seekbar", TRUE);
    public static final BooleanSetting SHOW_SEEKBAR_THUMBNAIL = new BooleanSetting(
            "show_seekbar_thumbnail",
            TRUE
    );
    public static final BooleanSetting STOP_VIDEO_LOOPING = new BooleanSetting("stop_video_looping", FALSE, true);
    public static final BooleanSetting RESUME_VIDEO_AFTER_SCROLL = new BooleanSetting(
            "resume_video_after_scroll",
            FALSE,
            true
    );
    public static final BooleanSetting OPEN_EXTERNAL_LINKS = new BooleanSetting("open_external_links", TRUE);
    public static final BooleanSetting ALWAYS_SHOW_PUBLISH_DATE = new BooleanSetting("always_show_publish_date", TRUE, true);
    public static final BooleanSetting CLEAR_DISPLAY = new BooleanSetting("clear_display", FALSE);
    public static final BooleanSetting FOLDABLE_SPLIT_VIEW = new BooleanSetting("foldable_split_view", FALSE, true);
    public static final BooleanSetting COMMENT_SORT_FORCE_SHOW = new BooleanSetting(
            "comment_sort_force_show",
            FALSE,
            true
    );
    public static final IntegerSetting FOLDABLE_SPLIT_VIEW_MIN_WIDTH_DP = new IntegerSetting(
            "foldable_split_view_min_width_dp",
            600,
            true,
            Setting.parent(FOLDABLE_SPLIT_VIEW)
    );
    public static final BooleanSetting COPY_COMMENTS_WITHOUT_USERNAME = new BooleanSetting("copy_comments_without_username", TRUE);
    public static final FloatSetting REMEMBERED_SPEED = new FloatSetting("remembered_speed_v2", 1.0f);
    public static final BooleanSetting ENABLE_LONG_PRESS_SPEED_LOCK = new BooleanSetting("enable_long_press_speed_lock", FALSE, true);
    public static final BooleanSetting DISABLE_LONG_PRESS_QUICK_SHARE =
            new BooleanSetting("disable_long_press_quick_share", FALSE);
    public static final BooleanSetting DISABLE_LONG_PRESS_REPOST =
            new BooleanSetting("disable_long_press_repost", FALSE);
    public static final BooleanSetting ENABLE_NON_PERSONALIZED_SEARCH =
            new BooleanSetting("enable_non_personalized_search", FALSE, true);
    public static final BooleanSetting ENABLE_LIVE_SEARCH =
            new BooleanSetting("enable_live_search", FALSE, true);
    public static final BooleanSetting SIM_SPOOF = new BooleanSetting("simspoof", FALSE, true);
    public static final StringSetting SIM_SPOOF_ISO = new StringSetting("simspoof_iso", "us");
    public static final StringSetting SIMSPOOF_MCCMNC = new StringSetting("simspoof_mccmnc", "310260");
    public static final StringSetting SIMSPOOF_OP_NAME = new StringSetting("simspoof_op_name", "T-Mobile");
    public static final BooleanSetting SHARE_SHEET_SEND_TO = new BooleanSetting("share_sheet_send_to", TRUE, true);
    // Keep the original key so existing installations retain the user's choice.
    public static final BooleanSetting FORCE_SHOW_AUTO_SCROLL = new BooleanSetting(
            "share_sheet_force_auto_scroll",
            FALSE,
            true
    );
    public static final BooleanSetting SHARE_SHEET_CHANNELS = new BooleanSetting("share_sheet_channels", TRUE, true);
    public static final StringSetting SHARE_SHEET_CHANNELS_ENABLED = new StringSetting(
            "share_sheet_channels_enabled",
            ShareChannelOptions.defaultEnabledKeys(),
            true,
            Setting.parent(SHARE_SHEET_CHANNELS)
    );
    public static final StringSetting SHARE_SHEET_CHANNELS_OBSERVED = new StringSetting(
            "share_sheet_channels_observed",
            "",
            false,
            false
    );
    public static final BooleanSetting SHARE_SHEET_ACTIONS = new BooleanSetting("share_sheet_actions", TRUE, true);
    public static final StringSetting SHARE_SHEET_ACTIONS_ENABLED = new StringSetting(
            "share_sheet_actions_enabled",
            VideoActionOptions.defaultEnabledKeys(),
            true,
            Setting.parent(SHARE_SHEET_ACTIONS)
    );
    public static final StringSetting SHARE_SHEET_ACTIONS_OBSERVED = new StringSetting(
            "share_sheet_actions_observed",
            "",
            false,
            false
    );

    public static final BooleanSetting FAVORITE_PLAYLIST_GRID = new BooleanSetting("favorite_playlist_grid", FALSE, true);
    public static final BooleanSetting FAVORITE_PLAYLIST_SEARCH = new BooleanSetting("favorite_playlist_search", FALSE, true);
    public static final BooleanSetting LIKED_VIDEOS_SEARCH = new BooleanSetting("liked_videos_search", FALSE, true);
    public static final BooleanSetting LIKED_VIDEOS_SERVER_SEARCH = new BooleanSetting("liked_videos_server_search", TRUE, true);
    public static final BooleanSetting CHOOSE_COLLECTION_SEARCH = new BooleanSetting("choose_collection_search", FALSE, true);
    public static final BooleanSetting KEEP_COLLECTIONS_LOADED = new BooleanSetting("keep_collections_loaded", FALSE);
    public static final StringSetting COLLECTION_SORT = new StringSetting("collection_sort", "normal");
    public static final BooleanSetting COLLECTION_VIDEOS_SEARCH = new BooleanSetting("collection_videos_search", FALSE, true);
    public static final BooleanSetting INBOX_ACTIVITY_SEARCH = new BooleanSetting("inbox_activity_search", FALSE, true);
    public static final BooleanSetting FAVORITES_RETRY = new BooleanSetting("favorites_retry", TRUE);
    // Ported from Hushfeed.
    public static final BooleanSetting KEEP_FAVORITES_TAB = new BooleanSetting("keep_favorites_tab", TRUE, true);
    /** The collections popup from holding the bookmark, dark when TikTok is. */
    public static final BooleanSetting DARK_QUICK_FAVORITES = new BooleanSetting("dark_quick_favorites", TRUE);
    public static final BooleanSetting SHOW_EXACT_COUNTS = new BooleanSetting("show_exact_counts", FALSE);
    public static final BooleanSetting EXPAND_ACTIVITY_LIST = new BooleanSetting("expand_activity_list", FALSE);
    public static final BooleanSetting COPY_IDS = new BooleanSetting("copy_ids", TRUE);
    public static final BooleanSetting BLOCK_AUTHOR_BUTTON = new BooleanSetting("block_author_button", FALSE, true);
    public static final StringSetting BLOCK_AUTHOR_BUTTON_POSITION = new StringSetting("block_author_button_position", "");
    public static final BooleanSetting NOT_INTERESTED_BUTTON = new BooleanSetting("not_interested_button", FALSE);
    public static final StringSetting NOT_INTERESTED_BUTTON_POSITION = new StringSetting("not_interested_button_position", "");
    /** Quietens the feed while a comment sheet is open. */
    public static final BooleanSetting PAUSE_ON_COMMENTS = new BooleanSetting("pause_on_comments", FALSE, true);
    /** Holds the feed on returning to the app until the reader taps. */
    public static final BooleanSetting NO_RESUME_ON_FOREGROUND = new BooleanSetting("no_resume_on_foreground", FALSE, true);
    /** Holds the first feed video of a launcher start until the reader taps. */
    public static final BooleanSetting PAUSE_FIRST_VIDEO = new BooleanSetting("pause_first_video", FALSE, true);
    /** Keeps a paused video paused. Reads the pre-pause callback, which arrived in Android 10. */
    public static final BooleanSetting DOUBLE_TAP_SPLIT_ZONES = new BooleanSetting("double_tap_split_zones", FALSE);
    public static final StringSetting DOUBLE_TAP_ACTION = new StringSetting("double_tap_action", "default",
            false, Setting.parentNot(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_TOP_LEFT_ACTION = new StringSetting("double_tap_top_left_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_TOP_RIGHT_ACTION = new StringSetting("double_tap_top_right_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_BOTTOM_LEFT_ACTION = new StringSetting("double_tap_bottom_left_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    public static final StringSetting DOUBLE_TAP_BOTTOM_RIGHT_ACTION = new StringSetting("double_tap_bottom_right_action",
            "default", false, Setting.parent(DOUBLE_TAP_SPLIT_ZONES));
    // Comment tools.
    public static final BooleanSetting COMMENT_KEYWORD_FILTER = new BooleanSetting("comment_keyword_filter", FALSE);
    public static final StringSetting COMMENT_BLOCKED_KEYWORDS = new StringSetting("comment_blocked_keywords", "");
    public static final StringSetting COMMENT_BLOCKED_USERS = new StringSetting("comment_blocked_users", "");
    public static final BooleanSetting BLOCK_FROM_COMMENT = new BooleanSetting("block_from_comment", FALSE);
    /** Adds Block this commenter to the menu a long press on a comment opens. */
    public static final BooleanSetting BLOCK_FROM_COMMENT_MENU = new BooleanSetting("block_from_comment_menu", FALSE);
    public static final BooleanSetting HIDE_COMMENT_LIKE_COUNT = new BooleanSetting("hide_comment_like_count", FALSE, true);
    public static final BooleanSetting HIDE_COMMENT_DISLIKE = new BooleanSetting("hide_comment_dislike", FALSE, true);
    public static final BooleanSetting COMMENT_SEARCH = new BooleanSetting("comment_search", FALSE);
    public static final BooleanSetting COMMENT_SEARCH_FOLDED = new BooleanSetting("comment_search_folded", FALSE);
    public static final BooleanSetting COMMENT_LINKS = new BooleanSetting("comment_links", FALSE);
    public static final BooleanSetting HIDE_COMMENT_MEDIA = new BooleanSetting("hide_comment_media", FALSE);
    public static final BooleanSetting HIDE_SPAM_COMMENTS = new BooleanSetting("hide_spam_comments", FALSE);
    public static final BooleanSetting HIDE_COMMENT_POLLS = new BooleanSetting("hide_comment_polls", FALSE);
    public static final BooleanSetting HIDE_COMMENT_REPLY_PREVIEWS = new BooleanSetting("hide_comment_reply_previews", FALSE);
    public static final BooleanSetting HIDE_COMMENT_SURVEYS = new BooleanSetting("hide_comment_surveys", FALSE);
    public static final BooleanSetting HIDE_COMMENT_BOX_BUTTONS = new BooleanSetting("hide_comment_box_buttons", FALSE);
    public static final BooleanSetting SHOW_POLL_RESULTS = new BooleanSetting("show_poll_results", FALSE);
    public static final BooleanSetting CAPTION_OPENS_COMMENTS = new BooleanSetting("caption_opens_comments", FALSE);
    public static final BooleanSetting CAPTION_ABOVE_COMMENTS = new BooleanSetting("caption_above_comments", FALSE);
    public static final BooleanSetting HIDE_COMMENT_SEARCH_SUGGESTIONS = new BooleanSetting("hide_comment_search_suggestions", FALSE, true);
    public static final BooleanSetting COMPACT_COMMENT_HEADER = new BooleanSetting("compact_comment_header", FALSE, true);
    public static final BooleanSetting LARGER_COMMENT_LIKE_TARGET = new BooleanSetting("larger_comment_like_target", FALSE, true);
    /** Hushfeed's Hide comment eggs patch is not ported; its CommentTools hook stays unused. */
    public static final BooleanSetting HIDE_COMMENT_EGGS = new BooleanSetting("hide_comment_eggs", FALSE);
    public static final BooleanSetting KEEP_PAUSED_ON_RETURN = new BooleanSetting("keep_paused_on_return", FALSE,
            () -> android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q);
    /** Favorites waiting to be sent again. Internal state, not exported. */
    public static final StringSetting FAVORITES_RETRY_QUEUE = new StringSetting("favorites_retry_queue", "", false, false);

    static {
        if (!DOWNLOAD_PATHS_MIGRATED.get()) {
            String legacyPath = DOWNLOAD_PATH.get();
            DOWNLOAD_VIDEO_PATH.save(legacyPath);
            DOWNLOAD_PHOTO_PATH.save(legacyPath);
            DOWNLOAD_STICKER_PATH.save(legacyPath);
            DOWNLOAD_PATHS_MIGRATED.save(TRUE);
        }
    }

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting ALLOW_ADD_TO_STORY =
            new BooleanSetting("allow_add_to_story", FALSE);
    public static final BooleanSetting ALLOW_DUET_AND_STITCH =
            new BooleanSetting("allow_duet_and_stitch", FALSE);
    /**
     * Has TikTok read its own HD upload choice as on; the Always upload in HD patch. Read as each
     * post is prepared, so no restart.
     */
    public static final BooleanSetting ALWAYS_UPLOAD_HD = new BooleanSetting("always_upload_hd", FALSE);
    public static final BooleanSetting BLOCK_ADVERTISING_ID = new BooleanSetting("block_advertising_id", FALSE);
    public static final BooleanSetting BLOCK_CLIPBOARD_READS = new BooleanSetting("block_clipboard_reads", FALSE);
    public static final BooleanSetting BLOCK_CONTACT_LIST = new BooleanSetting("block_contact_list", FALSE);
    public static final BooleanSetting BLOCK_INSTALLED_APPS = new BooleanSetting("block_installed_apps", FALSE);
    public static final BooleanSetting BLOCK_LOCATION = new BooleanSetting("block_location", FALSE);
    public static final BooleanSetting BLOCK_MOTION_SENSORS = new BooleanSetting("block_motion_sensors", FALSE);
    /** TikTok's "Videos you might like" pushes. On by default: they're promotion, not people. */
    public static final BooleanSetting BLOCK_SUGGESTED_VIDEO_NOTIFICATIONS =
            new BooleanSetting("block_suggested_video_notifications", TRUE);
    public static final BooleanSetting BLOCK_WEBVIEW_JS_INTERFACES = new BooleanSetting("block_webview_js_interfaces", FALSE);
    public static final BooleanSetting CAMERA_MIC_INDICATOR = new BooleanSetting("camera_mic_indicator", FALSE);
    public static final BooleanSetting DISABLE_ANALYTICS = new BooleanSetting("disable_analytics", FALSE);
    public static final BooleanSetting FREEZE_REMOTE_CONFIG = new BooleanSetting("freeze_remote_config", FALSE);
    public static final BooleanSetting HIDE_LAUNCHER_SHORTCUTS =
            new BooleanSetting("hide_launcher_shortcuts", FALSE);
    /**
     * Stops TikTok telling people you have read their messages: the request that marks a chat as read is not
     * sent. Off by default. See HideReadReceipts.
     */
    public static final BooleanSetting HIDE_READ_RECEIPTS =
            new BooleanSetting("hide_read_receipts", FALSE);
    public static final BooleanSetting HIDE_ROOT = new BooleanSetting("hide_root", FALSE, true);
    public static final BooleanSetting HIDE_VPN = new BooleanSetting("hide_vpn", FALSE);
    public static final BooleanSetting KEEP_APP_LANGUAGE = new BooleanSetting("keep_app_language", FALSE);
    /**
     * Skips TikTok's brightness boost in the camera, editor and post screens, and the full
     * brightness the cameras' front flash and fill light store (issue #200). The patch is in the
     * default selection, so the switch starts off.
     */
    public static final BooleanSetting KEEP_CAMERA_BRIGHTNESS =
            new BooleanSetting("keep_camera_brightness", FALSE);
    /**
     * Plays the audio TikTok mutes on a post whose sound was pulled; the Keep pulled sounds
     * patch. Read as each video starts, so no restart.
     */
    public static final BooleanSetting KEEP_PULLED_SOUNDS = new BooleanSetting("keep_pulled_sounds", FALSE);
    /**
     * Whether {@link #HIDE_LAUNCHER_SHORTCUTS} has taken the launcher shortcuts away and not yet
     * put them back. No row of its own: it is how turning that switch back off knows there is
     * something to ask TikTok to rebuild, rather than asking on behalf of somebody who never
     * turned it on. Kept out of import and export for the same reason. It describes what happened
     * on one phone, and restoring it onto another would have that phone ask TikTok to rebuild
     * shortcuts nothing had removed.
     */
    public static final BooleanSetting LAUNCHER_SHORTCUTS_REMOVED =
            new BooleanSetting("launcher_shortcuts_removed", FALSE, false, false);
    public static final BooleanSetting LIFT_LENGTH_LIMITS = new BooleanSetting("lift_length_limits", FALSE);
    /**
     * Hides TikTok's AI dub tracks so videos and mini dramas play their original audio; the
     * Play original audio patch. Read as each video is prepared, so no restart.
     */
    public static final BooleanSetting ORIGINAL_AUDIO = new BooleanSetting("original_audio", FALSE);
    public static final BooleanSetting PLAY_SDR = new BooleanSetting("play_sdr", FALSE);
    public static final BooleanSetting PREFER_H264 = new BooleanSetting("prefer_h264", FALSE);
    /**
     * Which TikTok and account the last server settings store that went through came from, as
     * "version code/uid" with the uid empty when it wasn't known, or empty when TikTok hasn't
     * stored any since the patch went in. No row of its own: a freeze turned on before TikTok ever
     * stored any would leave it on nothing but its built-in defaults, and one held across a TikTok
     * update or an account switch would keep values the new build or account was never sent, so a
     * start with the freeze on lets every store through when this names another TikTok or
     * account. Kept out of import and export, since it describes this phone.
     */
    public static final StringSetting REMOTE_CONFIG_STAMP =
            new StringSetting("remote_config_stamp", "", false, false);
    public static final BooleanSetting SKIP_PASSKEY_SIGN_IN = new BooleanSetting("skip_passkey_sign_in", FALSE);
    public static final BooleanSetting SKIP_SPLASH_AD = new BooleanSetting("skip_splash_ad", FALSE, true);
    public static final BooleanSetting STOP_AI_PROFILING = new BooleanSetting("stop_ai_profiling", FALSE, true);
    public static final BooleanSetting STOP_BENCHMARK_RUNS = new BooleanSetting("stop_benchmark_runs", FALSE);
    public static final BooleanSetting STOP_SEARCH_AUTOPLAY = new BooleanSetting("stop_search_autoplay", FALSE);
    public static final BooleanSetting STOP_SEARCH_HISTORY = new BooleanSetting("stop_search_history", FALSE);
    public static final BooleanSetting STOP_WATCH_HISTORY = new BooleanSetting("stop_watch_history", FALSE);
    public static final BooleanSetting TURN_OFF_HAPTICS = new BooleanSetting("turn_off_haptics", FALSE);
    public static final BooleanSetting TURN_OFF_SCREEN_TRANSITIONS =
            new BooleanSetting("turn_off_screen_transitions", FALSE);
    public static final BooleanSetting UNCAP_REFRESH_RATE =
            new BooleanSetting("uncap_refresh_rate", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /** Cover the window with half the crop of fill and half the stretch of stretch (#421). */
    public static final BooleanSetting BLEND_VIDEO_TO_SCREEN =
            new BooleanSetting("blend_video_to_screen", FALSE);
    public static final BooleanSetting CHECK_SAVED_VIDEOS = new BooleanSetting("check_saved_videos", FALSE);
    public static final BooleanSetting COMMENTS_FULL_HEIGHT = new BooleanSetting("comments_full_height", FALSE);
    public static final BooleanSetting DISCOVER_SEARCH_BAR_ONLY = new BooleanSetting("discover_search_bar_only", FALSE);
    /** TikTok's two Thoughts gates answer yes (#186). A restart, since TikTok keeps what it built. */
    public static final BooleanSetting ENABLE_THOUGHTS = new BooleanSetting("enable_thoughts", FALSE, true);
    /** The opposite: crop the video until it covers the window (issue #29). Fit wins when both are on. */
    public static final BooleanSetting FILL_VIDEO_TO_SCREEN =
            new BooleanSetting("fill_video_to_screen", FALSE);
    /** With Fill on, wide and square videos are cropped to cover the window too (#505, after #394). */
    public static final BooleanSetting FILL_WIDE_VIDEOS =
            new BooleanSetting("fill_wide_videos", FALSE, false, Setting.parent(FILL_VIDEO_TO_SCREEN));
    public static final BooleanSetting FIT_VIDEO_TO_SCREEN =
            new BooleanSetting("fit_video_to_screen", FALSE);
    /** With Fit on, a tall window like a folded phone's front screen is filled instead (#345). */
    public static final BooleanSetting FIT_FILLS_TALL_SCREEN =
            new BooleanSetting("fit_fills_tall_screen", FALSE, false, Setting.parent(FIT_VIDEO_TO_SCREEN));
    public static final StringSetting HIDDEN_PROFILE_SHORTCUTS = new StringSetting("hidden_profile_shortcuts", "");
    /**
     * The "+ Add bio" prompt on your own profile when it has no bio (#466), and the tip bubbles
     * TikTok points at things there (#546). Read whenever the header binds or a tip opens.
     */
    public static final BooleanSetting HIDE_ADD_BIO = new BooleanSetting("hide_add_bio", FALSE);
    /** The Check your sources banner across the top of a video (TikTok's Know the facts), and the prompt it raises when you share one. */
    public static final BooleanSetting HIDE_CHECK_YOUR_SOURCES = new BooleanSetting("hide_check_your_sources", FALSE);
    public static final BooleanSetting HIDE_GRID_VIEW_COUNT = new BooleanSetting("hide_grid_view_count", FALSE);
    /** The Balance cell in your profile's menu (#194). Read each time the menu is built. */
    public static final BooleanSetting HIDE_PROFILE_MENU_BALANCE = new BooleanSetting("hide_profile_menu_balance", FALSE);
    /** The row of app icons under TikTok Minis in your profile's menu (#230). Read each time the menu is built. */
    public static final BooleanSetting HIDE_PROFILE_MENU_MINIS_ICONS = new BooleanSetting("hide_profile_menu_minis_icons", FALSE);
    /** The Thoughts bubble above a profile picture (#122). Read when a profile's picture is built. */
    public static final BooleanSetting HIDE_PROFILE_THOUGHTS = new BooleanSetting("hide_profile_thoughts", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_REWARDS = new BooleanSetting("hide_search_rewards", FALSE, true);
    public static final BooleanSetting HIDE_SEARCH_SUGGESTIONS = new BooleanSetting("hide_search_suggestions", FALSE);
    public static final BooleanSetting HIDE_SENSITIVE_WARNINGS = new BooleanSetting("hide_sensitive_warnings", FALSE);
    /** Jam Sound and Use sound at the bottom of a sound's page (#535). */
    public static final BooleanSetting HIDE_SOUND_PAGE_BUTTONS =
            new BooleanSetting("hide_sound_page_buttons", FALSE);
    /** The Check sources banner on a video TikTok flags as unverified, and the share warnings that read it. */
    public static final BooleanSetting HIDE_UNVERIFIED_NOTICES = new BooleanSetting("hide_unverified_notices", FALSE);
    /**
     * Cover the window with the middle of the video kept at its own shape (#421). TikTok picks
     * the view it plays into as the player starts, so it takes a restart.
     */
    public static final BooleanSetting KEEP_MIDDLE_VIDEO_TO_SCREEN =
            new BooleanSetting("keep_middle_video_to_screen", FALSE, true);
    /** A check mark on profile grids for videos in the record the check above keeps. */
    public static final BooleanSetting MARK_SAVED_VIDEOS = new BooleanSetting(
            "mark_saved_videos", FALSE, false, Setting.parent(CHECK_SAVED_VIDEOS));
    public static final StringSetting PROFILE_SHORTCUT_PICKS = new StringSetting("profile_shortcut_picks", "");
    public static final StringSetting PROFILE_TAB_ORDER = new StringSetting("profile_tab_order", "");
    public static final StringSetting PROFILE_TAB_PICKS = new StringSetting("profile_tab_picks", "");
    public static final BooleanSetting PUBLISH_DATE_ON_GRID = new BooleanSetting("publish_date_on_grid", FALSE);
    /** Where the grid's date goes against the view count: under, beside or above (#546). */
    public static final StringSetting PUBLISH_DATE_GRID_SPOT = new StringSetting("publish_date_grid_spot", "under",
            false, Setting.parent(PUBLISH_DATE_ON_GRID));
    /** The country as its flag in place of its two letters, by the creator's name and a comment's time (#157). */
    public static final BooleanSetting REGION_AS_FLAG = new BooleanSetting("region_as_flag", FALSE);
    /** The two letters kept after the flag, so a flag nobody knows still names its country (#547). */
    public static final BooleanSetting REGION_FLAG_WITH_CODE = new BooleanSetting("region_flag_with_code", FALSE,
            false, Setting.parent(REGION_AS_FLAG));
    /**
     * Lets the video draw down behind TikTok's bottom tab bar and takes the bar's own background
     * away, so the tabs sit over the picture (#145). VideoOverlayHider collapses the spacer under
     * each video and swaps the bar's background for a clear one, and puts both back when this goes
     * off or Hushfeed is paused.
     */
    public static final BooleanSetting SEE_THROUGH_BOTTOM_BAR = new BooleanSetting("see_through_bottom_bar", FALSE);
    /**
     * With See-through bottom bar, has TikTok draw feed video into its own window instead of on a
     * layer of its own (#232), which some phones (an Honor X9c) blink when the video slides under
     * the clear bar. SeeThroughVideoLayer answers the player's view gate; TikTok reads it as the
     * player starts, so it takes a restart.
     */
    public static final BooleanSetting SEE_THROUGH_VIDEO_IN_WINDOW = new BooleanSetting(
            "see_through_video_in_window", FALSE, true, Setting.parent(SEE_THROUGH_BOTTOM_BAR));
    public static final BooleanSetting SHOW_AUTHOR_HANDLE = new BooleanSetting("show_author_handle", FALSE);
    public static final BooleanSetting SHOW_AUTHOR_REGION = new BooleanSetting("show_author_region", FALSE);
    /** The country a commenter's account is set to, after the comment's time. Read on each bind. */
    public static final BooleanSetting SHOW_COMMENTER_REGION = new BooleanSetting("show_commenter_region", FALSE);
    /** Cover the window with the whole video by stretching it instead of cropping (#406). */
    public static final BooleanSetting STRETCH_VIDEO_TO_SCREEN =
            new BooleanSetting("stretch_video_to_screen", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /** Three stops below the smallest size on TikTok's own Text size slider (#476). */
    public static final BooleanSetting SMALLER_TEXT_SIZES = new BooleanSetting("smaller_text_sizes", FALSE, true);
    /**
     * Which of those stops the slider was last confirmed on: 0 for none of them, 1 to 3 from the
     * one next to TikTok's smallest down. No row: the slider writes it (SmallerTextSizes).
     */
    public static final IntegerSetting SMALLER_TEXT_SIZE_LEVEL =
            new IntegerSetting("smaller_text_size_level", 0); // shortcut: no withRange in czyeru; only the slider code writes 0 to 3

    // Ported from Hushfeed at b05529fe9.
    /** The country and the post time on a line of their own under the caption, off the creator's row (#410). */
    public static final BooleanSetting COUNTRY_DATE_UNDER_CAPTION = new BooleanSetting("country_date_under_caption", FALSE);
    /** How solid that line is drawn, as a percentage of the name's color (#500). */
    public static final IntegerSetting COUNTRY_DATE_OPACITY = new IntegerSetting("country_date_opacity", 100,
            Setting.parent(COUNTRY_DATE_UNDER_CAPTION)); // shortcut: Hushfeed clamps this to 10..100 (withRange); czyeru's IntegerSetting can't
    /** A dark shadow under that line's letters, so it reads on a bright video (#500). */
    public static final BooleanSetting COUNTRY_DATE_SHADOW = new BooleanSetting("country_date_shadow", FALSE,
            Setting.parent(COUNTRY_DATE_UNDER_CAPTION));
    /** That line's own text size in points; 0 keeps the size of the post time it carries (#500). */
    public static final IntegerSetting COUNTRY_DATE_TEXT_SIZE = new IntegerSetting("country_date_text_size", 0,
            Setting.parent(COUNTRY_DATE_UNDER_CAPTION)); // shortcut: Hushfeed clamps this to 0..48 (withRange); czyeru's IntegerSetting can't
    public static final BooleanSetting HIDE_PROFILE_ADD_FRIENDS = new BooleanSetting("hide_profile_add_friends", FALSE);
    /** The profile views button and Add friends at the top of your Profile tab (#158). Read on each layout. */
    public static final BooleanSetting HIDE_PROFILE_VIEWS_BUTTON = new BooleanSetting("hide_profile_views_button", FALSE);
    public static final StringSetting PROFILE_SHORTCUT_CATALOG = new StringSetting("profile_shortcut_catalog", "");
    public static final BooleanSetting SHOW_ENGAGEMENT_RATE = new BooleanSetting("show_engagement_rate", FALSE);

    // Ported from Hushfeed at b05529fe9.
    public static final BooleanSetting ALLOW_SCREEN_CAPTURE = new BooleanSetting("allow_screen_capture", FALSE, true);
    public static final StringSetting BLOCKED_SOUND_IDS = new StringSetting("blocked_sound_ids", "");
    public static final StringSetting BLOCKED_SOUND_NAMES = new StringSetting("blocked_sound_names", "");
    public static final StringSetting BOTTOM_TAB_NAME_FRIENDS = new StringSetting("bottom_tab_name_friends", "");
    public static final StringSetting BOTTOM_TAB_NAME_HOME = new StringSetting("bottom_tab_name_home", "");
    public static final StringSetting BOTTOM_TAB_NAME_INBOX = new StringSetting("bottom_tab_name_inbox", "");
    public static final StringSetting BOTTOM_TAB_NAME_PROFILE = new StringSetting("bottom_tab_name_profile", "");
    public static final StringSetting BOTTOM_TAB_NAME_SHOP = new StringSetting("bottom_tab_name_shop", "");
    /** Folds the Likes list's rows into one row per liked comment or video. Read per loaded page. */
    public static final BooleanSetting BUNDLE_ACTIVITY_LIKES = new BooleanSetting("bundle_activity_likes", FALSE);
    /** Each commenter's name in a color of its own, the same for that account every time. Read on each bind. */
    public static final BooleanSetting COLOR_COMMENTER_NAMES = new BooleanSetting("color_commenter_names", FALSE);
    public static final BooleanSetting CONFIRM_COMMENT_LIKE = new BooleanSetting("confirm_comment_like", FALSE);
    public static final BooleanSetting CONFIRM_FOLLOW = new BooleanSetting("confirm_follow", FALSE);
    public static final BooleanSetting CONFIRM_LIKE = new BooleanSetting("confirm_like", FALSE);
    public static final BooleanSetting CONFIRM_QUICK_REPOST = new BooleanSetting("confirm_quick_repost", FALSE);
    public static final BooleanSetting CONFIRM_STORY_LIKE = new BooleanSetting("confirm_story_like", FALSE);
    /**
     * Mute feed videos. Whether the feed is muted right now is the phone's state, like the volume,
     * so a backup doesn't carry it; paused, Hushfeed plays the feed with sound as TikTok would.
     */
    public static final BooleanSetting FEED_MUTED = new BooleanSetting("feed_muted", FALSE, false, false);
    public static final BooleanSetting FEED_MUTE_BUTTON = new BooleanSetting("feed_mute_button", FALSE);
    /** TikTok's audio focus waits for a video to play, so opening the app or a chat leaves other apps' music alone (#283). */
    public static final BooleanSetting FOCUS_WAITS_FOR_VIDEO = new BooleanSetting("focus_waits_for_video", FALSE);
    /** The names under the bottom tab icons, and a name of the user's own for each; empty keeps TikTok's. Read before each frame. */
    public static final BooleanSetting HIDE_BOTTOM_TAB_LABELS = new BooleanSetting("hide_bottom_tab_labels", FALSE);
    public static final BooleanSetting HIDE_SEEN_VIDEOS = new BooleanSetting("hide_seen_videos", FALSE, true);
    /** Holding TikTok's own save button in the right column downloads the video (#433). */
    public static final BooleanSetting HOLD_SAVE_TO_DOWNLOAD = new BooleanSetting("hold_save_to_download", FALSE);
    public static final StringSetting LONG_PRESS_ACTION = new StringSetting("long_press_action", "default");
    /** Keeps the small long-press share sheet everywhere, For You included; wins over the two full-menu switches (#334). */
    public static final BooleanSetting LONG_PRESS_COMPACT_MENU =
            new BooleanSetting("long_press_compact_menu", FALSE, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    /** The same For You menu for a long press on a video opened from search results (#120). */
    public static final BooleanSetting LONG_PRESS_FULL_MENU_IN_SEARCH =
            new BooleanSetting("long_press_full_menu_in_search", FALSE, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    /** A long press on a video from someone's profile opens For You's full menu (#120). */
    public static final BooleanSetting LONG_PRESS_FULL_MENU_ON_PROFILES =
            new BooleanSetting("long_press_full_menu_on_profiles", FALSE, new Setting.Availability() {
                // Only a long press left to TikTok opens its menu at all.
                @Override
                public boolean isAvailable() {
                    return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    private static final Setting.Availability RAIL_HOLD_POSSIBLE = new Setting.Availability() {
        @Override
        public boolean isAvailable() {
            return !GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue())
                    && !(EDGE_SEEK.savedValue() && EDGE_SEEK_SECONDS.savedValue() > 0);
        }
    };
    /** A long press on Comment plays at the hold speed instead of opening the emoji row. */
    public static final BooleanSetting RAIL_HOLD_COMMENT =
            new BooleanSetting("rail_hold_comment", FALSE, RAIL_HOLD_POSSIBLE);
    /** A long press on Favorites plays at the hold speed instead of offering a new collection. */
    public static final BooleanSetting RAIL_HOLD_FAVORITES =
            new BooleanSetting("rail_hold_favorites", FALSE, RAIL_HOLD_POSSIBLE);
    /** A long press on Share plays at the hold speed instead of opening the quick share row. */
    public static final BooleanSetting RAIL_HOLD_SHARE =
            new BooleanSetting("rail_hold_share", FALSE, RAIL_HOLD_POSSIBLE);
    /**
     * How much of a video, in percent, has to play before it counts as seen. Zero keeps the
     * original rule (a tenth of the video, one to five seconds). 90 is the top because the
     * last progress report before a loop can land anywhere in the final second.
     */
    public static final IntegerSetting SEEN_VIDEO_MARK_PERCENT =
            new IntegerSetting("seen_video_mark_percent", 0); // shortcut: Hushfeed clamps this to 0..90 (withRange); czyeru's IntegerSetting can't
    public static final IntegerSetting SEEN_VIDEO_RETENTION_DAYS =
            new IntegerSetting("seen_video_retention_days", 30); // shortcut: Hushfeed clamps this to 0..3650 (withRange); czyeru's IntegerSetting can't
    /**
     * A commenter's @username in place of their display name, and in a reply's label once the
     * person it answers has been drawn. Read on each comment bind, so no restart.
     */
    public static final BooleanSetting SHOW_COMMENTER_HANDLE = new BooleanSetting("show_commenter_handle", FALSE);
    /** Block sound under Save on a sound's own page. On, since the patch itself is the opt-in. */
    public static final BooleanSetting SOUND_PAGE_BLOCK_BUTTON =
            new BooleanSetting("sound_page_block_button", TRUE);
    /** Whether the split page's lower list was closed with its button; kept until it's brought back. */
    public static final BooleanSetting SPLIT_ACTIVITY_BOTTOM_HIDDEN = new BooleanSetting("split_activity_bottom_hidden", FALSE);
    /** Whether the split page shows likes above comments; flipped with its swap button. */
    public static final BooleanSetting SPLIT_ACTIVITY_LIKES_FIRST = new BooleanSetting("split_activity_likes_first", FALSE);
    /** Shows the Activity page as comments on top and likes below. Read when the page opens. */
    public static final BooleanSetting SPLIT_ACTIVITY_LIST = new BooleanSetting("split_activity_list", FALSE);

    // Ported from Hushfeed at b05529fe9.
    /**
     * How far a Seek back / forward double tap jumps (#555). It means something only while a double
     * tap in use is set to it: the plain choice, or a corner's with Double tap by corner on.
     */
    public static final IntegerSetting DOUBLE_TAP_SEEK_SECONDS = new IntegerSetting("double_tap_seek_seconds", 10,
            false, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    if (!DOUBLE_TAP_SPLIT_ZONES.savedValue()) {
                        return GestureActions.SEEK.equals(DOUBLE_TAP_ACTION.savedValue());
                    }
                    return GestureActions.SEEK.equals(DOUBLE_TAP_TOP_LEFT_ACTION.savedValue())
                            || GestureActions.SEEK.equals(DOUBLE_TAP_TOP_RIGHT_ACTION.savedValue())
                            || GestureActions.SEEK.equals(DOUBLE_TAP_BOTTOM_LEFT_ACTION.savedValue())
                            || GestureActions.SEEK.equals(DOUBLE_TAP_BOTTOM_RIGHT_ACTION.savedValue());
                }
            }); // shortcut: Hushfeed clamps this to 1..60 (withRange); czyeru's IntegerSetting can't
    public static final BooleanSetting EDGE_SEEK = new BooleanSetting("edge_seek", FALSE);
    public static final IntegerSetting EDGE_SEEK_SECONDS =
            new IntegerSetting("edge_seek_seconds", 5, false, Setting.parent(EDGE_SEEK)); // shortcut: Hushfeed clamps this to 0..60 (withRange); czyeru's IntegerSetting can't
    /** A list of the videos watched, with who posted them and their captions, on the phone (#172). */
    public static final BooleanSetting LOCAL_WATCH_HISTORY = new BooleanSetting("local_watch_history", FALSE);
    /**
     * The Long press choice runs only on the left and right thirds of the video, so a press in the
     * middle still opens TikTok's own menu (#136). It means something only while the choice is one
     * Hushfeed takes.
     */
    public static final BooleanSetting LONG_PRESS_SIDES_ONLY =
            new BooleanSetting("long_press_sides_only", FALSE, new Setting.Availability() {
                @Override
                public boolean isAvailable() {
                    return GestureActions.takesLongPress(LONG_PRESS_ACTION.savedValue());
                }
            });
    /** What a left swipe on a feed video does: TikTok's creator profile, nothing, or the comments. */
    public static final StringSetting SWIPE_LEFT_ACTION = new StringSetting("swipe_left_action", "default");
}
