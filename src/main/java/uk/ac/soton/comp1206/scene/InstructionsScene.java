package uk.ac.soton.comp1206.scene;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.GameBoard;
import uk.ac.soton.comp1206.component.PieceBoard;
import uk.ac.soton.comp1206.game.GamePiece;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;

import java.util.Objects;

/**
 * The instructions scene is responsible for telling the user how to play the game
 */
public class InstructionsScene extends BaseScene {
    private static final Logger logger = LogManager.getLogger(InstructionsScene.class);

    public InstructionsScene(GameWindow gameWindow) {
        super(gameWindow);
        logger.info("Creating Instructions Scene");
    }

    /**
     * If any key is pressed, return to the start menu
     */
    public void initialise() {
        this.scene.setOnKeyPressed((e) -> this.gameWindow.startMenu());
    }

    /**
     * Building the scene
     */
    @Override
    public void build() {
        logger.info("Building instructions scene");
        this.root = new GamePane(this.gameWindow.getWidth(), this.gameWindow.getHeight());
        StackPane instructionsPane = new StackPane();
        instructionsPane.setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
        instructionsPane.setMaxWidth(this.gameWindow.getWidth());
        instructionsPane.setMaxHeight(this.gameWindow.getHeight());
        instructionsPane.getStyleClass().add("instruction_background");
        this.root.getChildren().add(instructionsPane);
        BorderPane mainPane = new BorderPane();
        instructionsPane.getChildren().add(mainPane);
        VBox vBox = new VBox();
        BorderPane.setAlignment(vBox, Pos.CENTER);
        vBox.setAlignment(Pos.TOP_CENTER);
        mainPane.setCenter(vBox);
        ImageView instructionImage = new ImageView(Objects.requireNonNull(this.getClass().getResource("/images/Instructions.png")).toExternalForm());
        instructionImage.setFitWidth((double)this.gameWindow.getWidth() / 1.5);
        instructionImage.setPreserveRatio(true);
        vBox.getChildren().add(instructionImage);
        GridPane gridPane = new GridPane();
        vBox.getChildren().add(gridPane);
        gridPane.setAlignment(Pos.BOTTOM_CENTER);
        gridPane.setVgap(10.0);
        gridPane.setHgap(10.0);
        int counter = 0;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 5; x++) {
                if (counter < 15) {
                    GamePiece gamePiece = GamePiece.createPiece(counter);
                    PieceBoard pieceBoard = new PieceBoard(3, 3, (double)(this.gameWindow.getWidth() / 12), (double)(this.gameWindow.getWidth() / 12));
                    pieceBoard.setNext(gamePiece);
                    pieceBoard.setDisplayOnly(true);
                    gridPane.add(pieceBoard, x, y);
                    counter++;
                }
            }
        }
    }
}