package racing.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the whole track layout: road shape, checkpoints, finish line and
 * track objects. Nothing about the layout is stored in the vehicle classes.
 * The road is the area between two ellipses.
 */
public class Track {
    public static final double WIDTH = 1000;
    public static final double HEIGHT = 700;
    public static final double CX = 500, CY = 350;
    public static final double OUTER_RX = 450, OUTER_RY = 300;
    public static final double INNER_RX = 250, INNER_RY = 130;

    private final List<Rect> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();
    private final Rect finishLine = new Rect(500, 480, 12, 170);

    public Track() {
        // Checkpoints in driving order (counter-clockwise on screen)
        checkpoints.add(new Rect(700, 430, 14, 200));   // bottom right
        checkpoints.add(new Rect(740, 340, 220, 20));   // right
        checkpoints.add(new Rect(490, 40, 20, 190));    // top
        checkpoints.add(new Rect(40, 340, 220, 20));    // left
        checkpoints.add(new Rect(300, 420, 14, 210));   // bottom left

        // Obstacles
        objects.add(new Obstacle(850, 250));
        objects.add(new Obstacle(650, 100));
        objects.add(new Obstacle(300, 120));
        objects.add(new Obstacle(130, 450));
        objects.add(new Obstacle(380, 590));
        objects.add(new Obstacle(760, 580));
        // Boosts
        objects.add(new Boost(900, 400));
        objects.add(new Boost(400, 135));
        objects.add(new Boost(150, 250));
        objects.add(new Boost(620, 565));
        // Oil spills (bonus)
        objects.add(new OilSpill(560, 135));
        objects.add(new OilSpill(100, 330));
        objects.add(new OilSpill(820, 520));
        objects.add(new OilSpill(260, 560));
    }

    public boolean isOnRoad(double px, double py) {
        double ox = (px - CX) / OUTER_RX, oy = (py - CY) / OUTER_RY;
        double ix = (px - CX) / INNER_RX, iy = (py - CY) / INNER_RY;
        boolean insideOuter = ox * ox + oy * oy <= 1;
        boolean insideInner = ix * ix + iy * iy < 1;
        return insideOuter && !insideInner;
    }

    public List<Rect> getCheckpoints() { return checkpoints; }
    public List<TrackObject> getObjects() { return objects; }
    public Rect getFinishLine() { return finishLine; }
}
