package racing.model;

/** Speed pad: 2 seconds of extra speed. Stays on the track. */
public class Boost extends TrackObject {
    public static final double DURATION = 2.0;

    public Boost(double x, double y) { super(x - 25, y - 15, 50, 30); }

    @Override
    public void applyEffect(Vehicle v) { v.applyBoost(DURATION); }

    @Override
    public String getKind() { return "boost"; }
}
