package uk.ac.soton.comp1206.scene;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.game.Game;
import uk.ac.soton.comp1206.game.Multimedia;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;
import uk.ac.soton.comp1206.component.ScoresList;
import java.util.Iterator;

/**
 * The scores scene handles the calculations for scores and whether the new score that the player has achieved needs to be added to the scoreboard
 */
public class ScoresScene extends BaseScene {
    private static final Logger logger = LogManager.getLogger(ScoresScene.class);

    /**
     * Gives access to the main game
     */
    private Game game;

    /**
     * The player's name
     */
    private StringProperty name = new SimpleStringProperty("");

    /**
     * The score
     */
    private Pair<String, Integer> nameAndScore;

    /**
     * A list of scores
     */
    private ObservableList<Pair<String, Integer>> scoreList;

    /**
     * whether there is a new high score
     */
    private boolean newHighScore = false;

    /**
     * The text that shows if there is a high score
     */
    private Text highScoreText;

    /**
     * The score box
     */
    private VBox scoreBox;

    /**
     * Whether the scores should be displayed
     */
    private BooleanProperty showScores = new SimpleBooleanProperty(false);

    /**
     * Gives access to the ScoresList class
     */
    private ScoresList scoresList;

    /**
     * The main pane
     */
    private BorderPane mainPane;

    /**
     * makes a new scores scene
     * @param gameWindow the Game Window this will be displayed in
     * @param game the game that will be used
     */
    public ScoresScene(GameWindow gameWindow, Game game) {
        super(gameWindow);
        logger.info("Creating Score Scene");
        this.game = game;
    }

    /**
     * Plays the ending music and  escapes to menu on a key press
     */
    @Override
    public void initialise() {
        Multimedia.playBackgroundMusic("end.wav", false);
        this.checkScores();
        if (!this.game.getScores().isEmpty()) {
            this.name.set(this.game.nameProperty().getValue());
        }
        this.scene.setOnKeyPressed((e) -> this.gameWindow.startMenu());
    }

    /**
     * builds the scores scene
     */
    @Override
    public void build() {
        logger.info("Building " + this.getClass().getName());
        this.root = new GamePane(this.gameWindow.getWidth(), this.gameWindow.getHeight());
        StackPane scoresPane = new StackPane();
        scoresPane.setMaxWidth(this.gameWindow.getWidth());
        scoresPane.setMaxHeight(this.gameWindow.getHeight());
        scoresPane.getStyleClass().add("scores-background");
        this.root.getChildren().add(scoresPane);
        this.mainPane = new BorderPane();
        scoresPane.getChildren().add(this.mainPane);
        this.scoreBox = new VBox();
        this.scoreBox.setAlignment(Pos.CENTER);
        this.scoreBox.setPadding(new Insets(10, 10, 10, 10));
        this.scoreBox.setSpacing(20.0);
        this.mainPane.setCenter(this.scoreBox);
        this.highScoreText = new Text("High Scores");
        this.highScoreText.setTextAlignment(TextAlignment.CENTER);
        VBox.setVgrow(this.highScoreText, Priority.ALWAYS);
        this.highScoreText.getStyleClass().add("title");
        this.highScoreText.setFill(Color.WHITESMOKE);
        GridPane scoreGrid = new GridPane();
        scoreGrid.visibleProperty().bind(this.showScores);
        scoreGrid.setAlignment(Pos.CENTER);
        scoreGrid.setHgap(200.0);
        this.scoreBox.getChildren().add(scoreGrid);
        this.scoresList = new ScoresList();
        GridPane.setHalignment(this.scoresList, HPos.CENTER);
        scoreGrid.add(this.scoresList, 0, 1);
        if (this.game.getScores().isEmpty()) {
            this.scoreList = FXCollections.observableArrayList(ScoresList.readscores());
        } else {
            this.scoreList = FXCollections.observableArrayList(this.game.getScores());
        }

        this.scoreList.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        SimpleListProperty<Pair<String, Integer>> wrapper = new SimpleListProperty<>(this.scoreList);
        this.scoresList.score().bind(wrapper);
        this.scoresList.name().bind(this.name);
    }

    /**
     * Checks if there is a new highscore and if there is, adds it to the correct spot in the file
     */
    public void checkScores() {
        logger.info("Checking scores");
            int score = this.game.getScoreInt();
            int lowestScore = 0;
            int counter = 0;
            if (this.scoreList.size() > 0) {
                lowestScore = (Integer)((Pair<?, ?>)this.scoreList.get(this.scoreList.size() - 1)).getValue();
            }
            if (this.scoreList.size() < 10) {
                this.newHighScore = true;
            }

            Iterator iterator;
            Pair newScore;
            if (score > lowestScore) {
                for(iterator = this.scoreList.iterator(); iterator.hasNext(); counter++) {      //iterating through scores to see if new score is higher
                    newScore = (Pair)iterator.next();
                    if ((Integer)newScore.getValue() < score) {
                        logger.info("Score came in position {} on the leaderboard", counter);
                        this.newHighScore = true;
                        break;
                    }
                }
            }
            if (!this.newHighScore) {
                logger.info("No new high score");
                this.showScores();
            } else {
                logger.info("high score achieved");
                this.highScoreText.setText("High score achieved");
                TextField name = new TextField();
                name.setPromptText("Enter name");
                name.setPrefWidth((double)(this.gameWindow.getWidth() / 2));
                name.requestFocus();
                this.scoreBox.getChildren().add(1, name);
                Button button = new Button("Submit");
                button.setDefaultButton(true);
                this.scoreBox.getChildren().add(2, button);
                int finalCounter = counter;
                button.setOnAction((e) -> {
                    String newName = name.getText().replace(":", "");
                    this.name.set(newName);
                    this.scoreBox.getChildren().remove(1);
                    this.scoreBox.getChildren().remove(1);
                    this.nameAndScore = new Pair<>(newName, score);
                    if (this.newHighScore) {
                        this.scoreList.add(finalCounter, this.nameAndScore);
                        this.scoresList.scores.add(finalCounter, this.nameAndScore);
                        this.scoreList.remove(10);
                        this.scoresList.scores.remove(10);
                    }
                    ScoresList.writeScores(this.scoreList);
                    logger.info("Scores written");
                    this.newHighScore = false;
                    this.showScores();
                });
            }
    }

    /**
     * Displays the scores
     */
    public void showScores() {
        this.scene.setOnKeyPressed((e) -> {
            if (!this.newHighScore) {
                Multimedia.playBackgroundMusic("menu.wav", true);
                this.gameWindow.startMenu();
            }
        });
        this.showScores.set(true);
        this.scoresList.updateList();
        this.scoresList.show();
    }
}
