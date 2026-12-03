package cat.ttcuz.framework.plugin;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * A view floating over TikTok (API 5, permission "float"): put in a corner, dragged by the finger, sticking to the
 * nearer side when let go, and back where it was left the next time. Built with ttcuz().floating(activity, view),
 * set up with the calls below, then show(). It goes when the plugin stops.
 */
public final class Floating {
    private final PluginContext owner;
    private final Activity activity;
    private final View view;
    private final SharedPreferences prefs;
    private int gravity = Gravity.BOTTOM | Gravity.END, margin, width = ViewGroup.LayoutParams.WRAP_CONTENT, height = ViewGroup.LayoutParams.WRAP_CONTENT;
    private boolean draggable, snap;
    private String remember;
    private View handle;

    Floating(PluginContext owner, Activity activity, View view, SharedPreferences prefs) {
        this.owner = owner; this.activity = activity; this.view = view; this.prefs = prefs;
        this.margin = owner.dp(12);
    }

    /** Its size in px (ViewGroup.LayoutParams.WRAP_CONTENT by default). */
    public Floating size(int width, int height) { this.width = width; this.height = height; return this; }
    /** The corner or side it starts in: android.view.Gravity (BOTTOM | END by default). */
    public Floating anchor(int gravity) { this.gravity = gravity; return this; }
    /** Room from the screen's edges, px (12 dp by default). */
    public Floating margin(int px) { this.margin = px; return this; }
    /** Moved by the finger: anywhere on it, or only by handle() when one is set. */
    public Floating draggable(boolean on) { this.draggable = on; return this; }
    public Floating handle(View handle) { this.handle = handle; return this; }
    /** Let go, it goes to the nearer side of the screen. */
    public Floating snapToEdges(boolean on) { this.snap = on; return this; }
    /** Where it was left is kept under this name and used again next time. */
    public Floating rememberPosition(String name) { this.remember = name; return this; }

    public Floating show() {
        View placed = owner.overlay(activity, view, gravity);
        if (placed == null) return this;
        FrameLayout.LayoutParams at = (FrameLayout.LayoutParams) view.getLayoutParams();
        at.width = width; at.height = height;
        at.setMargins(margin, margin, margin, margin);
        view.setLayoutParams(at);
        if (remember != null && prefs.contains("float." + remember + ".x")) {
            view.setTranslationX(prefs.getFloat("float." + remember + ".x", 0f));
            view.setTranslationY(prefs.getFloat("float." + remember + ".y", 0f));
        }
        view.setVisibility(View.VISIBLE);
        if (draggable) drag(handle != null ? handle : view);
        return this;
    }

    public void hide() { view.setVisibility(View.GONE); }
    public void toggle() { if (isShown()) hide(); else if (view.getParent() == null) show(); else view.setVisibility(View.VISIBLE); }
    public boolean isShown() { return view.getParent() != null && view.getVisibility() == View.VISIBLE; }
    public void dismiss() { owner.removeOverlay(view); }
    /** Moves it by this much from where it was anchored, px. */
    public void move(float x, float y) { view.setTranslationX(x); view.setTranslationY(y); save(); }

    private void drag(View by) {
        final float[] start = new float[4];
        final boolean[] moved = {false};
        by.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    start[0] = e.getRawX(); start[1] = e.getRawY(); start[2] = view.getTranslationX(); start[3] = view.getTranslationY();
                    moved[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getRawX() - start[0], dy = e.getRawY() - start[1];
                    if (!moved[0] && Math.hypot(dx, dy) < owner.dp(6)) return true;
                    moved[0] = true;
                    view.setTranslationX(start[2] + dx);
                    view.setTranslationY(start[3] + dy);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!moved[0]) { if (e.getActionMasked() == MotionEvent.ACTION_UP) v.performClick(); return true; }
                    if (snap && view.getParent() instanceof View) {
                        View parent = (View) view.getParent();
                        float left = view.getLeft() + view.getTranslationX(), centre = left + view.getWidth() / 2f;
                        float target = centre < parent.getWidth() / 2f ? margin : parent.getWidth() - margin - view.getWidth();
                        view.animate().translationX(view.getTranslationX() + target - left).setDuration(180L)
                                .withEndAction(this::save).start();
                    } else save();
                    return true;
            }
            return false;
        });
    }

    private void save() {
        if (remember == null) return;
        prefs.edit().putFloat("float." + remember + ".x", view.getTranslationX()).putFloat("float." + remember + ".y", view.getTranslationY()).apply();
    }
}
