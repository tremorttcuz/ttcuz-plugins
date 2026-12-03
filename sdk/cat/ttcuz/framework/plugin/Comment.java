package cat.ttcuz.framework.plugin;

/** A comment under a post (API 5). */
public interface Comment {
    String id();
    String text();
    User author();
    long createdAt();
    long likes();
    boolean isReply();
    String parentId();
    Object raw();
}
