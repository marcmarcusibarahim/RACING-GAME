package racing.model;

/** The race rules. Pure game logic, no JavaFX. */
public class Race {
    public enum State { COUNTDOWN, RUNNING, FINISHED }

    private final Track track = new Track();
    private final Vehicle[] vehicles = new Vehicle[2];
    private final Controls[] controls = { new Controls(), new Controls() };
    private final int totalLaps;

    private State state = State.COUNTDOWN;
    private double countdown = 3.0;
    private double raceTime = 0;
    private int winner = -1;
    private double winTime;

    public Race(Vehicle p1, Vehicle p2, int totalLaps) {
        this.vehicles[0] = p1;
        this.vehicles[1] = p2;
        this.totalLaps = totalLaps;
        // different start positions, behind the start line, facing right
        p1.placeAt(430, 525, 0);
        p2.placeAt(430, 595, 0);
    }

    public void update(double dt) {
        switch (state) {
            case COUNTDOWN:
                countdown -= dt;
                if (countdown <= 0) { state = State.RUNNING; raceTime = 0; }
                break;
            case RUNNING:
                raceTime += dt;
                for (int i = 0; i < 2; i++) updatePlayer(i, dt);
                break;
            default:
                break;
        }
    }

    private void updatePlayer(int i, double dt) {
        Vehicle v = vehicles[i];
        v.update(dt, controls[i], track);
        Rect box = v.getBounds();

        // polymorphism: no type checks, just applyEffect()
        for (TrackObject o : track.getObjects()) {
            if (o.isActive() && box.intersects(o.getBounds())) o.applyEffect(v);
        }

        // checkpoints must be crossed in order
        int idx = v.getCheckpointIndex();
        if (idx < track.getCheckpoints().size()) {
            if (box.intersects(track.getCheckpoints().get(idx))) v.nextCheckpoint();
        } else if (box.intersects(track.getFinishLine())) {
            // all checkpoints done -> finish line counts the lap
            v.completeLap();
            if (v.getLap() >= totalLaps && state == State.RUNNING) {
                state = State.FINISHED;
                winner = i;
                winTime = raceTime;
            }
        }
    }

    public Track getTrack() { return track; }
    public Vehicle getVehicle(int i) { return vehicles[i]; }
    public Controls getControls(int i) { return controls[i]; }
    public int getTotalLaps() { return totalLaps; }
    public State getState() { return state; }
    public double getCountdown() { return countdown; }
    public double getRaceTime() { return raceTime; }
    public int getWinner() { return winner; }
    public double getWinTime() { return winTime; }
}
