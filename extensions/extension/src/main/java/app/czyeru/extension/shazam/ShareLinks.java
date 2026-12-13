package app.czyeru.extension.shazam;

import android.content.ClipData;
import android.content.Intent;
import android.content.IntentSender;
import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes tracking parameters from links in shared or copied text. The patch sends Shazam's
 * share sheet, copy and putExtra(EXTRA_TEXT) calls here, with the same arguments.
 * Any text that isn't a link, and any parameter not listed here, stays as it is.
 */
@SuppressWarnings("unused")
public final class ShareLinks {
    private static final String TAG = "czyeru-shazam";

    private static final Pattern LINK = Pattern.compile("https?://[^\\s<>\"']+", Pattern.CASE_INSENSITIVE);

    /** Removed from every link. */
    private static final Set<String> TRACKING_EVERYWHERE = set(
            "fbclid", "gclid", "igsh", "igshid", "mc_cid", "mc_eid", "_branch_match_id", "_branch_referrer");

    /** Apple's affiliate and campaign codes. "i" (the song in an album link) and "l" (language) stay. */
    private static final Set<String> TRACKING_APPLE = set("at", "ct", "itsct", "itscg", "ls", "uo", "pt", "mttnsubad");

    /** Share IDs that tie a link to the person who shared it. */
    private static final Set<String> TRACKING_SPOTIFY = set("si");
    private static final Set<String> TRACKING_YOUTUBE = set("si", "feature", "pp");

    private ShareLinks() {}

    // region Calls the patch sends here

    public static Intent createChooser(Intent target, CharSequence title) {
        cleanIntent(target);
        return Intent.createChooser(target, title);
    }

    @android.annotation.TargetApi(22)
    public static Intent createChooser(Intent target, CharSequence title, IntentSender sender) {
        cleanIntent(target);
        return Intent.createChooser(target, title, sender);
    }

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        return ClipData.newPlainText(label, clean(text));
    }

    public static Intent putExtra(Intent intent, String name, String value) {
        if (Intent.EXTRA_TEXT.equals(name) && value != null) value = clean(value).toString();
        return intent.putExtra(name, value);
    }

    public static Intent putExtra(Intent intent, String name, CharSequence value) {
        if (Intent.EXTRA_TEXT.equals(name)) value = clean(value);
        return intent.putExtra(name, value);
    }

    // endregion

    private static void cleanIntent(Intent intent) {
        if (intent == null) return;
        try {
            CharSequence text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            CharSequence cleaned = clean(text);
            if (cleaned != text) intent.putExtra(Intent.EXTRA_TEXT, cleaned.toString());
        } catch (Exception ex) {
            Log.w(TAG, "Could not clean the shared text", ex);
        }
    }

    /** The text with its links cleaned, or the same object when nothing changed. */
    public static CharSequence clean(CharSequence text) {
        if (text == null || text.length() == 0) return text;
        try {
            String original = text.toString();
            Matcher matcher = LINK.matcher(original);
            StringBuilder result = null;
            int copied = 0;
            while (matcher.find()) {
                String link = matcher.group();
                // Punctuation right after a link usually ends the sentence, not the link.
                int end = link.length();
                while (end > 0 && ".,;:!?)]}".indexOf(link.charAt(end - 1)) >= 0) end--;
                String trimmed = link.substring(0, end);
                String cleaned = cleanLink(trimmed);
                if (cleaned.equals(trimmed)) continue;

                if (result == null) result = new StringBuilder(original.length());
                result.append(original, copied, matcher.start()).append(cleaned);
                copied = matcher.start() + end;
            }
            if (result == null) return text;
            result.append(original, copied, original.length());
            return result.toString();
        } catch (Exception ex) {
            Log.w(TAG, "Could not clean a shared link", ex);
            return text;
        }
    }

    static String cleanLink(String link) {
        int query = link.indexOf('?');
        if (query < 0) return link;
        int fragment = link.indexOf('#', query);
        String base = link.substring(0, query);
        String params = fragment < 0 ? link.substring(query + 1) : link.substring(query + 1, fragment);
        String tail = fragment < 0 ? "" : link.substring(fragment);

        String host = host(base);
        // Shazam's own song, artist, album and concert links work without any parameter.
        if (host.equals("shazam.com") || host.endsWith(".shazam.com") || host.equals("shz.am")) {
            return base + tail;
        }

        StringBuilder kept = new StringBuilder();
        for (String param : params.split("&")) {
            if (param.isEmpty()) continue;
            int equals = param.indexOf('=');
            String key = (equals < 0 ? param : param.substring(0, equals)).toLowerCase(Locale.ROOT);
            if (isTracking(host, key)) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(param);
        }
        return kept.length() == 0 ? base + tail : base + '?' + kept + tail;
    }

    private static boolean isTracking(String host, String key) {
        if (key.startsWith("utm_") || TRACKING_EVERYWHERE.contains(key)) return true;
        if (isHost(host, "apple.com") || host.equals("apple.co")) return TRACKING_APPLE.contains(key);
        if (isHost(host, "spotify.com") || host.equals("spotify.link")) return TRACKING_SPOTIFY.contains(key);
        if (isHost(host, "youtube.com") || host.equals("youtu.be")) return TRACKING_YOUTUBE.contains(key);
        return false;
    }

    private static boolean isHost(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    /** The lower-case host of an http(s) link without its query, or "" when there is none. */
    private static String host(String base) {
        int start = base.indexOf("://");
        if (start < 0) return "";
        start += 3;
        int end = base.length();
        for (int i = start; i < base.length(); i++) {
            char c = base.charAt(i);
            if (c == '/' || c == ':') {
                end = i;
                break;
            }
        }
        String host = base.substring(start, end).toLowerCase(Locale.ROOT);
        int at = host.lastIndexOf('@');
        return at < 0 ? host : host.substring(at + 1);
    }

    private static Set<String> set(String... values) {
        return new HashSet<>(Arrays.asList(values));
    }
}
