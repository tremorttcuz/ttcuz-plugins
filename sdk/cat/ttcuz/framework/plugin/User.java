package cat.ttcuz.framework.plugin;

/** A TikTok account (API 5), read by the mod. */
public interface User {
    String id();
    /** The @name, without the @. */
    String handle();
    String name();
    String avatarUrl();
    String bio();
    long followers();
    long following();
    boolean isMe();
    boolean isFollowedByMe();
    boolean isVerified();
    boolean isPrivate();
    /** TikTok's own object (User), or null when only the id is known. */
    Object raw();
}
