package racing.model;

/** The current input state of one player. */
public class Controls {
    private boolean accelerate, brake, left, right;

    public boolean isAccelerate() { return accelerate; }
    public boolean isBrake() { return brake; }
    public boolean isLeft() { return left; }
    public boolean isRight() { return right; }

    public void set(boolean accelerate, boolean brake, boolean left, boolean right) {
        this.accelerate = accelerate;
        this.brake = brake;
        this.left = left;
        this.right = right;
    }
}
