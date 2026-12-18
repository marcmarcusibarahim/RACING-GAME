package racing.model;

/**
 * Abstract base class of every vehicle. Contains NO JavaFX code.
 * Physics: the vehicle has a heading (radians) and always moves in the
 * direction it faces using cos/sin. Handling controls the turn rate.
 */
public abstract class Vehicle {
    public static final double SIZE = 30;          // collision box size
    private static final double BRAKE_FORCE = 420;
    private static final double FRICTION = 140;
    private static final double GRASS_FACTOR = 0.35;
    private static final double BOOST_FACTOR = 1.5;

    private final String name;
    private final double maxSpeed;      // px / second
    private final double acceleration;  // px / second^2
    private final double handling;      // 1..10 (higher = turns faster)

    private double x, y;
    private double heading;             // radians, 0 = facing right
    private double speed;
    private int lap;
    private int checkpointIndex;
    private double boostTimer;
    private double controlLossTimer;    // oil / crash: steering disabled
    private boolean onGrass;

    protected Vehicle(String name, double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    // ---------- abstract behaviour (each vehicle is different) ----------
    /** Reaction when hitting an obstacle. */
    public abstract void onCollision();
    /** Short text describing the special behaviour (shown in the menu). */
    public abstract String getSpecialEffect();

    // ---------- helpers for subclasses / track objects ----------
    protected void reduceSpeed(double factor) { speed *= factor; }
    public void loseControl(double seconds) { controlLossTimer = Math.max(controlLossTimer, seconds); }
    public void applyBoost(double seconds) { boostTimer = seconds; }

    // ---------- placement ----------
    public void placeAt(double x, double y, double heading) {
        this.x = x; this.y = y; this.heading = heading;
        this.speed = 0; this.lap = 0; this.checkpointIndex = 0;
        this.boostTimer = 0; this.controlLossTimer = 0;
    }

    // ---------- game update ----------
    public void update(double dt, Controls c, Track track) {
        // timers
        if (boostTimer > 0) boostTimer -= dt;
        boolean noControl = controlLossTimer > 0;
        if (noControl) controlLossTimer -= dt;

        double top = maxSpeed * (isBoosted() ? BOOST_FACTOR : 1.0);

        // speed (gradual, according to acceleration)
        if (!noControl && c.isAccelerate()) {
            speed += (isBoosted() ? acceleration * 2 : acceleration) * dt;
        } else if (!noControl && c.isBrake()) {
            speed -= BRAKE_FORCE * dt;
        } else {
            // natural friction towards 0 (slow when sliding on oil)
            double f = (noControl ? FRICTION * 0.3 : FRICTION) * dt;
            if (speed > 0) speed = Math.max(0, speed - f);
            else if (speed < 0) speed = Math.min(0, speed + f);
        }
        if (speed > top) speed = Math.max(top, speed - 600 * dt);
        if (speed < -maxSpeed * 0.4) speed = -maxSpeed * 0.4;

        // grass slows the vehicle down
        onGrass = !track.isOnRoad(x, y);
        if (onGrass) {
            double cap = maxSpeed * GRASS_FACTOR;
            if (speed > cap) speed = Math.max(cap, speed - 500 * dt);
        }

        // steering: handling decides how fast the heading changes
        if (!noControl) {
            double turnRate = handling * 0.5;                       // rad / s
            double grip = Math.min(1.0, Math.abs(speed) / 100.0);   // can't turn when stopped
            double dir = speed >= 0 ? 1 : -1;
            if (c.isLeft())  heading -= turnRate * grip * dir * dt;
            if (c.isRight()) heading += turnRate * grip * dir * dt;
        }

        // move in the direction we are facing
        x += Math.cos(heading) * speed * dt;
        y += Math.sin(heading) * speed * dt;

        // screen walls: players can not leave the screen
        double half = SIZE / 2;
        if (x < half) { x = half; speed *= 0.5; }
        if (x > Track.WIDTH - half) { x = Track.WIDTH - half; speed *= 0.5; }
        if (y < half) { y = half; speed *= 0.5; }
        if (y > Track.HEIGHT - half) { y = Track.HEIGHT - half; speed *= 0.5; }
    }

    public Rect getBounds() { return new Rect(x - SIZE / 2, y - SIZE / 2, SIZE, SIZE); }

    // ---------- getters / controlled setters (encapsulation) ----------
    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }
    public double getSpeed() { return speed; }
    public int getLap() { return lap; }
    public int getCheckpointIndex() { return checkpointIndex; }
    public boolean isBoosted() { return boostTimer > 0; }
    public boolean isOutOfControl() { return controlLossTimer > 0; }
    public boolean isOnGrass() { return onGrass; }

    public void nextCheckpoint() { checkpointIndex++; }
    public void completeLap() { lap++; checkpointIndex = 0; }
}
