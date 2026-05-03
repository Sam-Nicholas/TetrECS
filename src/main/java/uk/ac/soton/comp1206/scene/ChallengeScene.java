package uk.ac.soton.comp1206.scene;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.*;
import uk.ac.soton.comp1206.game.Game;
import uk.ac.soton.comp1206.game.GamePiece;
import uk.ac.soton.comp1206.game.Multimedia;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;

import java.util.Collection;

/**
 * The Single Player challenge scene. Holds the UI for the single player challenge mode in the game.
 */
public class ChallengeScene extends BaseScene {

    private static final Logger logger = LogManager.getLogger(ChallengeScene.class);

    /**
     * A variable to access the current game
     */
    protected Game game;

    /**
     * The current score
     */
    protected IntegerProperty score = new SimpleIntegerProperty(0);

    /**
     * Whether the keyboard is used
     */
    protected BooleanProperty keyboard = new SimpleBooleanProperty(false);

    /**
     * The current gameboard
     */
    protected static GameBoard board;

    /**
     * The current piece
     */
    protected PieceBoard currentPiece;

    /**
     * The next piece in line
     */
    protected PieceBoard nextPiece;

    /**
     * The X coordinate of where the keyboard controls are pointing
     */
    protected int keyboardX = 0;

    /**
     * The Y coordinate of where the keyboard controls are pointing
     */
    protected int keyboardY = 0;

    /**
     * A timer to decrease the size of the timebar
     */
    protected TimeBar timer;

    /**
     * A stackpane so that the timer is able to run
     */
    private StackPane timerStackPane;

    /**
     * Create a new Single Player challenge scene
     *
     * @param gameWindow the Game Window
     */
    public ChallengeScene(GameWindow gameWindow) {
        super(gameWindow);
        logger.info("Creating Challenge Scene");
    }

    /**
     * Update the future pieces displayed
     * @param nextPiece the piece that is queued up
     */
    public void setPieces(GamePiece nextPiece) {
        logger.info("Setting " + String.valueOf(nextPiece) + " as current piece");
        this.currentPiece.setNext(nextPiece);
        this.nextPiece.setNext(this.game.getNextPiece());
    }

    /**
     * Build the Challenge window
     */
    @Override
    public void build() {
        logger.info("Building " + this.getClass().getName());

        this.setupGame();
        this.root = new GamePane(this.gameWindow.getWidth(), this.gameWindow.getHeight());
        StackPane challengePane = new StackPane();
        challengePane.setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
        challengePane.setMaxWidth(this.gameWindow.getWidth());
        challengePane.setMaxHeight(this.gameWindow.getHeight());
        challengePane.getStyleClass().add("challenge-background");
        this.root.getChildren().add(challengePane);
        BorderPane layout = new BorderPane();
        challengePane.getChildren().add(layout);
        board = new GameBoard(this.game.getGrid(), ((double) this.gameWindow.getWidth() / 2), ((double) this.gameWindow.getWidth() / 2));
        board.keyboardProperty().bind(this.keyboard);
        layout.setCenter(board);
        VBox sideBar = new VBox();
        sideBar.setAlignment(Pos.CENTER);
        sideBar.setSpacing(6.0);
        sideBar.setPadding(new Insets(5.0, 5.0, 5.0, 5.0));
        layout.setRight(sideBar);
        GridPane topBar = new GridPane();
        topBar.setPadding(new Insets(10.0, 10.0, 10.0, 10.0));
        layout.setTop(topBar);

        //SCORE
        VBox scoreBox = new VBox();
        scoreBox.setAlignment(Pos.CENTER);
        Text scoreLabel = new Text("Score");
        scoreLabel.getStyleClass().add("heading");
        scoreBox.getChildren().add(scoreLabel);
        Text scoreField = new Text("0");
        scoreField.getStyleClass().add("score");
        scoreField.textProperty().bind(Bindings.format("%d", game.scoreProperty()));
        scoreBox.getChildren().add(scoreField);
        topBar.add(scoreBox, 0, 0);

        //CHALLENGE MODE WRITING
        Text title = new Text("Challenge Mode");
        HBox.setHgrow(title, Priority.ALWAYS);
        title.getStyleClass().add("title");
        title.setTextAlignment(TextAlignment.CENTER);
        topBar.add(title, 1, 0);
        GridPane.setFillWidth(title, true);
        GridPane.setHgrow(title, Priority.ALWAYS);
        GridPane.setHalignment(title, HPos.CENTER);

        //LIVES
        VBox liveBox = new VBox();
        liveBox.setAlignment(Pos.CENTER);
        Text livesLabel = new Text("Lives");
        livesLabel.getStyleClass().add("heading");
        liveBox.getChildren().add(livesLabel);
        Text livesField = new Text("0");
        livesField.getStyleClass().add("lives");
        livesField.textProperty().bind(this.game.livesProperty().asString());
        liveBox.getChildren().add(livesField);
        topBar.add(liveBox, 2, 0);

        //LEVEL
        Text levelLabel = new Text("Level");
        levelLabel.getStyleClass().add("heading");
        sideBar.getChildren().add(levelLabel);
        Text levelField = new Text("0");
        levelField.getStyleClass().add("level");
        sideBar.getChildren().add(levelField);
        levelField.textProperty().bind(this.game.levelProperty().asString());

        //future pieces
        Text currentPieceLabel = new Text("Current Piece");
        currentPieceLabel.getStyleClass().add("heading");
        sideBar.getChildren().add(currentPieceLabel);
        this.currentPiece = new PieceBoard(3, 3, (double) (this.gameWindow.getWidth() / 6), (double) (this.gameWindow.getWidth() / 6));
        this.currentPiece.showCentre(true);
        this.currentPiece.setDisplayOnly(true);
        this.currentPiece.setOnBlockClick(this::rotateBlock);
        sideBar.getChildren().add(this.currentPiece);

        Text nextPieceLabel = new Text("Next piece");
        nextPieceLabel.getStyleClass().add("heading");
        sideBar.getChildren().add(nextPieceLabel);
        this.nextPiece = new PieceBoard(3, 3, (double) (this.gameWindow.getWidth() / 6), (double) (this.gameWindow.getWidth() / 6));
        this.nextPiece.showCentre(true);
        this.nextPiece.setDisplayOnly(true);
        this.nextPiece.setOnBlockClick(this::swapPiece);

        //board
        board.setOnRightClick(this::rotateBlock);
        board.setOnBlockClick(this::blockClicked);
        sideBar.getChildren().add(this.nextPiece);

        //timer
        this.timerStackPane = new StackPane();
        layout.setBottom(this.timerStackPane);
        this.timer = new TimeBar();
        BorderPane.setMargin(this.timerStackPane, new Insets(5.0, 5.0, 5.0, 5.0));
        this.timerStackPane.getChildren().add(this.timer);
        StackPane.setAlignment(this.timer, Pos.CENTER_LEFT);
    }


    /**
     * Handle when a block is clicked
     *
     * @param gameBlock the Game Block that was clocked
     */
    private void blockClicked(GameBlock gameBlock) {
        if (game.blockClicked(gameBlock)){
            logger.info("clicked block");
            this.game.restartGameLoop();
        }
    }

    /**
     * Fades out the blocks that have been cleared
     * @param blocks A collection of blocks that were cleared
     */
    public void blocksCleared(Collection<GameBlockCoordinate> blocks) {
        for (GameBlockCoordinate block : blocks) {
            board.fadeOut(board.getBlock(block.getX(), block.getY()));
            ChallengeScene.board.remove(ChallengeScene.board.getBlock(block.getX(), block.getY()));
        }
        Multimedia.playSound("clearRow.mp3");
    }

    /**
     * Set up the game object and model
     */
    public void setupGame() {
        logger.info("Starting a new challenge");

        //Start new game
        this.game = new Game(5, 5);
    }

    /**
     * Initialise the scene and start the game
     */
    @Override
    public void initialise() {
        logger.info("Initialising Challenge");
        Multimedia.playBackgroundMusicFromStart("game_intro.wav", "game.wav");
        this.game.setOnBlocksCleared(this::blocksCleared);
        this.game.setNextPiece(this::setPieces);
        this.scene.setOnKeyPressed(this::keyPressed);
        this.game.setOnGameLoop(this::timerLoop);
        this.game.start();
        this.game.setOnGameEnd(() -> {
            this.endGame();
            this.gameWindow.startScores(this.game);
        });
    }

    /**
     * Changes the gradient colour for the loop timer
     * @param nextLoop the timing for the next loop
     */
    protected void timerLoop(int nextLoop) {
        logger.info("Game Loop");
        Timeline timeline = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(this.timer.fillProperty(), Color.GREEN)),
                new KeyFrame(Duration.ZERO, new KeyValue(this.timer.widthProperty(), this.timerStackPane.getWidth())),
                new KeyFrame(new Duration((double)nextLoop * 0.25), new KeyValue(this.timer.fillProperty(), Color.YELLOW)),
                new KeyFrame(new Duration((double)nextLoop * 0.50), new KeyValue(this.timer.fillProperty(), Color.ORANGE)),
                new KeyFrame(new Duration((double)nextLoop * 0.75), new KeyValue(this.timer.fillProperty(), Color.RED)),
                new KeyFrame(new Duration(nextLoop), new KeyValue(this.timer.widthProperty(), 0)));
        timeline.play();
    }

    public static void setScore(SimpleIntegerProperty score) {
        logger.info("Score is now {}", score);
    }

    /**
     * Decides what functions to execute depending on what key is inputted
     */
    private void keyPressed(KeyEvent keyEvent) {
        logger.info("Key pressed:  "+keyEvent.getCode());
        switch (keyEvent.getCode()) {
            case ESCAPE -> {
                this.endGame();
                this.gameWindow.startMenu();
            }
            case E, C, CLOSE_BRACKET -> this.rotateBlock(1);
            case Q, Z, OPEN_BRACKET -> this.rotateBlock(3);
            case SPACE, R -> this.swapPiece();
            case A, LEFT -> {
                if (this.keyboardX > 0) {
                    board.unhover(board.getBlock(this.keyboardX, this.keyboardY));
                    this.keyboardX--;
                }
            }
            case D, RIGHT -> {
                if (this.keyboardX < this.game.getCols() - 1) {
                    board.unhover(board.getBlock(this.keyboardX, this.keyboardY));
                    this.keyboardX++;
                }
            }
            case S, DOWN -> {
                if (this.keyboardY < this.game.getRows() - 1) {
                    board.unhover(board.getBlock(this.keyboardX, this.keyboardY));
                    this.keyboardY++;
                }
            }
            case W, UP -> {
                if (this.keyboardY > 0) {
                    board.unhover(board.getBlock(this.keyboardX, this.keyboardY));
                    this.keyboardY--;
                }
            }
            case ENTER, X -> this.blockClicked(board.getBlock(this.keyboardX, this.keyboardY));
            default -> logger.info("Invalid key pressed");
        }
        board.hover(board.getBlock(this.keyboardX, this.keyboardY));
    }

    /**
     * Rotates a block 90 degrees clockwise
     */
    private void rotateBlock() {
        this.rotateBlock(1);
    }

    /**
     * Rotates a block 90 degrees clockwise
     * @param gameBlock the block to rotate
     */
    protected void rotateBlock(GameBlock gameBlock){
        this.rotateBlock(1);
    }

    /**
     * Rotates a block a certain number of 90 degree rotations clockwise
     * @param rotations the number of clockwise rotatations
     */
    protected void rotateBlock(int rotations) {
        logger.info("Rotating block");
        Multimedia.playSound("rotate.wav");
        this.game.rotatePiece(rotations);
        this.currentPiece.setNext(this.game.getCurrentPiece());
    }

    /**
     * Swaps the current piece with the next piece
     * @param gameBlock the current block to swap
     */
    protected void swapPiece(GameBlock gameBlock) {
        this.swapPiece();
    }

    /**
     * Swaps the current piece with the next piece
     */
    protected void swapPiece() {
        logger.info("Swapping piece");
        Multimedia.playSound("rotate.wav");
        this.game.swapPiece();
        this.currentPiece.setNext(this.game.getCurrentPiece());
        this.nextPiece.setNext(this.game.getNextPiece());
    }

    /**
     * Ends the game and stops all media
     */
    private void endGame() {
        logger.info("Game ended");
        Multimedia.stopAll();
        this.game.stopGame();
    }
}
