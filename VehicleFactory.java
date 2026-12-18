package racing.model;

import java.util.List;

public class VehicleFactory {
    public static final List<String> NAMES = List.of("Sports Car", "Truck", "Bike");

    public static Vehicle create(String name) {
        switch (name) {
            case "Truck": return new Truck();
            case "Bike":  return new Bike();
            default:      return new SportsCar();
        }
    }
}
