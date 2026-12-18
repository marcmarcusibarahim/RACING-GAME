package racing.model;

/** Cone / barrel. Disappears after being hit (consistent for all obstacles). */
public class Obstacle extends TrackObject {
    public Obstacle(double x, double y) { super(x - 12, y - 12, 24, 24); }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();    // each vehicle reacts in its own way
        deactivate();
    }

    @Override
    public String getKind() { return "obstacle"; }
}
