package uk.ac.soton.comp1206.scene.menu;

import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.App;
import uk.ac.soton.comp1206.scene.BaseScene;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;

/**
 * The main menu of the game. Provides a gateway to the rest of the game.
 */
public class MenuScene extends BaseScene {

    private static final Logger logger = LogManager.getLogger(MenuScene.class);

    /**
     * Create a new menu scene
     * @param gameWindow the Game Window this will be displayed in
     */
    public MenuScene(GameWindow gameWindow) {
        super(gameWindow);
        logger.info("Creating Menu Scene");
    }

    /**
     * Build the menu layout
     */
    @Override
    public void build() {
        logger.info("Building " + this.getClass().getName());

        root = new GamePane(gameWindow.getWidth(),gameWindow.getHeight());

        var menuPane = new StackPane();
        menuPane.setMaxWidth(gameWindow.getWidth());
        menuPane.setMaxHeight(gameWindow.getHeight());
        menuPane.getStyleClass().add("menu-background");
        root.getChildren().add(menuPane);

        var mainPane = new BorderPane();
        menuPane.getChildren().add(mainPane);

        Menu menu = new Menu();
        BorderPane.setAlignment(menu, Pos.BASELINE_LEFT);
        menu.addItem("Single Player", this.gameWindow::startChallenge);
        menu.addItem("Instructions", this.gameWindow::startInstructionsScene);
        menu.addItem("Exit", () -> {
            App.getInstance().shutdown();
        });
        mainPane.setBottom(menu);

    }


    /**
     * Initialise the menu
     */
    @Override
    public void initialise() {
    }
}
