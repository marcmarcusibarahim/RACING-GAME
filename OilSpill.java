package racing.model;

/** Bonus: the vehicle loses steering for 1 second and slides straight. */
public class OilSpill extends TrackObject {
    public static final double DURATION = 1.0;

    public OilSpill(double x, double y) { super(x - 28, y - 28, 56, 56); }

    @Override
    public void applyEffect(Vehicle v) {
        if (!v.isOutOfControl()) v.loseControl(DURATION);
    }

    @Override
    public String getKind() { return "oil"; }
}
