package cat.ttcuz.framework.plugin;

import java.util.List;

/**
 * A video or photo post (API 5), read by the mod from TikTok's own object for every TikTok version it supports: a
 * plugin uses these instead of reflection on obfuscated names. What TikTok did not send is empty, 0 or false.
 */
public interface Post {
    String id();
    /** The link to share. */
    String url();
    String description();
    List<String> hashtags();
    User author();
    Sound sound();
    /** When it was posted, ms since 1970 (UTC). */
    long createdAt();
    /** How long the video is, ms (0 for photos). */
    long duration();
    int width();
    int height();
    PostStats stats();
    boolean isAd();
    boolean isLive();
    /** A carousel of pictures rather than a video. */
    boolean isPhotoMode();
    boolean isLikedByMe();
    boolean isSavedByMe();
    /** The video file's address, or "" when there is none. */
    String videoUrl();
    List<String> imageUrls();
    /** TikTok's own object (Aweme), for what the mod does not read. */
    Object raw();
}
