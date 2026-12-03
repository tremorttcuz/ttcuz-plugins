package cat.ttcuz.framework.plugin;

/** The colours the mod's screens use now (API 5): a plugin's own windows match them. */
public final class Theme {
    private final int accent, background, card, text;
    private final boolean dark;

    public Theme(int accent, int background, int card, int text) {
        this.accent = accent; this.background = background; this.card = card; this.text = text;
        this.dark = (0.299f * android.graphics.Color.red(background) + 0.587f * android.graphics.Color.green(background)
                + 0.114f * android.graphics.Color.blue(background)) / 255f < 0.5f;
    }

    public int accent() { return accent; }
    public int background() { return background; }
    public int card() { return card; }
    public int text() { return text; }
    /** Text that says less: captions, hints. */
    public int textMuted() { return (text & 0x00FFFFFF) | 0x99000000; }
    public int divider() { return (text & 0x00FFFFFF) | 0x1F000000; }
    public int danger() { return 0xFFE5484D; }
    public int success() { return 0xFF2FB869; }
    public boolean dark() { return dark; }
}
