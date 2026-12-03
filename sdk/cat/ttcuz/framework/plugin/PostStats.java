package cat.ttcuz.framework.plugin;

/** A post's counts (API 5). */
public interface PostStats {
    long likes();
    long comments();
    long shares();
    long views();
    long saves();
}
