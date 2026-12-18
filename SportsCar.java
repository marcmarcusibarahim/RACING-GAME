package racing.model;

public class SportsCar extends Vehicle {
    public SportsCar() { super("Sports Car", 340, 220, 6); }

    @Override
    public void onCollision() {
        reduceSpeed(0.6);
        loseControl(0.8);   // loses more control after hitting an obstacle
    }

    @Override
    public String getSpecialEffect() { return "Loses control for a moment after hitting an obstacle"; }
}
