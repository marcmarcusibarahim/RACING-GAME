package racing.model;

/** Base class for everything placed on the track (polymorphism). */
public abstract class TrackObject {
    private final double x, y, w, h;
    private boolean active = true;

    protected TrackObject(double x, double y, double w, double h) {
        this.x = x; this.y = y; this.w = w; this.h = h;
    }

    /** What happens to the vehicle touching this object. */
    public abstract void applyEffect(Vehicle v);
    /** Used only by the drawing code ("obstacle", "boost", "oil"). */
    public abstract String getKind();

    public Rect getBounds() { return new Rect(x, y, w, h); }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getW() { return w; }
    public double getH() { return h; }
    public boolean isActive() { return active; }
    protected void deactivate() { active = false; }
}
