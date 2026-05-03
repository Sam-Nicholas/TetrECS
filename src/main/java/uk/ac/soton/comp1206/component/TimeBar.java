package uk.ac.soton.comp1206.component;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * TimeBar is the rectangular bar at the bottom of ChallengeScene that shows how long there is left of the loop
 */
public class TimeBar extends Rectangle {

    /**
     * Sets the rectangle's height and colour
     */
    public TimeBar() {
        this.setHeight(20.0);
        this.setFill(Color.color(0.920, 0.360, 0.280));
    }
}
