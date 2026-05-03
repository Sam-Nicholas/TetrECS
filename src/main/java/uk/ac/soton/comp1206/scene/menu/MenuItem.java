package uk.ac.soton.comp1206.scene.menu;

import javafx.scene.Group;
import javafx.scene.text.Text;
import uk.ac.soton.comp1206.game.Multimedia;

/**
 * The menu items run a desired action when pressed
 */
public class MenuItem extends Group {

    /**
     * Creates a menu item
     * @param name the name of the item
     */
    public MenuItem(String name) {
        Text name1 = new Text(name);
        name1.getStyleClass().add("menuItem");
        this.getChildren().add(name1);
    }

    /**
     * Runs the respective action for the option
     * @param action what to execute when selected
     */
    public void runAction(Runnable action) {
        this.setOnMouseClicked((e) -> {
            Multimedia.playSound("level.wav");
            action.run();
        });
    }
}
