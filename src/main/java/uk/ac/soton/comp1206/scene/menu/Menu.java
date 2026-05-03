package uk.ac.soton.comp1206.scene.menu;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * The menu consists of multiple options which each execute different actions
 */
public class Menu extends Group {

    /**
     * An arraylist of all the menu items
     */
    private final ArrayList<MenuItem> items = new ArrayList<>();

    /**
     * The menu display box
     */
    private final VBox box = new VBox(6.0);

    /**
     * sets the position of the menu to the centre and styles it
     */
    public Menu() {
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("menu");
        this.getChildren().add(box);
    }

    /**
     * Adds an item to the menu
     * @param action the action to take when the menu option is selected
     * @param itemName the name of the menu item
     */
    public void addItem(String itemName, Runnable action) {
        MenuItem item = new MenuItem(itemName);
        items.add(item);
        box.getChildren().add(item);
        item.runAction(action);
    }
}
