package racing.model;

public class Bike extends Vehicle {
    public Bike() { super("Bike", 300, 170, 9); }

    @Override
    public void onCollision() {
        reduceSpeed(0.4);   // hitting an obstacle costs more speed
    }

    @Override
    public String getSpecialEffect() { return "Hitting an obstacle costs a lot of speed"; }
}
