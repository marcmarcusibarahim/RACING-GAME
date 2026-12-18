package racing.model;

public class Truck extends Vehicle {
    public Truck() { super("Truck", 220, 110, 4); }

    @Override
    public void onCollision() {
        reduceSpeed(0.92);  // obstacles slow it down much less
    }

    @Override
    public String getSpecialEffect() { return "Obstacles slow it down much less"; }
}
