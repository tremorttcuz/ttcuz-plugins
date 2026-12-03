package cat.ttcuz.framework.plugin;

/** A chat message (API 5). Needs "watch". */
public interface Message {
    String id();
    String conversationId();
    /** Who sent it: the id is always known, the rest only when TikTok has it at hand. */
    User from();
    String text();
    long time();
    boolean incoming();
    /** "text", "image", "video", "voice", "sticker" or "other". */
    String type();
    Object raw();
}
