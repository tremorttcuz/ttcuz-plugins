package cat.ttcuz.framework.plugin;

/** A post's sound (API 5). */
public interface Sound {
    String id();
    String title();
    String author();
    /** The sound file's address, or "". */
    String url();
    /** ms */
    long duration();
}
