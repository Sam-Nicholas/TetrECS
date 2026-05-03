package uk.ac.soton.comp1206.game;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.GameBlock;
import uk.ac.soton.comp1206.component.GameBlockCoordinate;
import uk.ac.soton.comp1206.component.ScoresList;
import uk.ac.soton.comp1206.event.GameEndListener;
import uk.ac.soton.comp1206.event.GameLoopListener;
import uk.ac.soton.comp1206.event.NextPieceListener;
import uk.ac.soton.comp1206.event.BlocksClearedListener;
import uk.ac.soton.comp1206.scene.ChallengeScene;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * The Game class handles the main logic, state and properties of the TetrECS game. Methods to manipulate the game state
 * and to handle actions made by the player should take place inside this class.
 */
public class Game {

    /**
     * Logger for debugging
     */
    private static final Logger logger = LogManager.getLogger(Game.class);

    /**
     * The object of the current piece
     */
    protected GamePiece currentPiece;

    /**
     * Allows us to put a time limit
     */
    protected final ScheduledExecutorService executor;

    /**
     * The piece that is up next (after the current piece)
     */
    protected GamePiece nextPiece;

    /**
     * The score
     */
    protected SimpleIntegerProperty score = new SimpleIntegerProperty(0);

    /**
     * The level
     */
    protected IntegerProperty level = new SimpleIntegerProperty(0);

    /**
     * The number of lives
     */
    protected IntegerProperty lives = new SimpleIntegerProperty(0);

    /**
     * The multiplier
     */
    protected IntegerProperty multiplier = new SimpleIntegerProperty(0);
       
    /**
     * Number of rows
     */
    protected final int rows;

    /**
     * Number of columns
     */
    protected final int cols;

    /**
     * The grid model linked to the game
     */
    protected final Grid grid;

    /**
     * A listener for the next piece
     */
    protected NextPieceListener NextPieceListener = null;

    /**
     * A listener for any blocks that are cleared
     */
    protected BlocksClearedListener blocksClearedListener = null;

    /**
     * A listener for each game loop
     */
    protected GameLoopListener gameLoopListener = null;

    /**
     * gets the next loop ready
     */
    protected ScheduledFuture<?> nextLoop;

    /**
     * A listener for the game ending
     */
    private GameEndListener gameEndListener = null;

    /**
     * The user's name (requested in scoring)
     */
    protected StringProperty name = new SimpleStringProperty();

    /**
     * An arrayList of scores (a username and a score)
     */
    protected ArrayList<Pair<String, Integer>> scores = new ArrayList<>();

    /**
     * Create a new game with the specified rows and columns. Creates a corresponding grid model.
     * @param cols number of columns
     * @param rows number of rows
     */
    public Game(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        this.executor = Executors.newSingleThreadScheduledExecutor();

        //Create a new grid model to represent the game state
        this.grid = new Grid(cols,rows);
    }

    /**
     * Start the game
     */
    public void start() {
        logger.info("Starting game");
        this.initialiseGame();
        this.startGameLoop();
    }

    /**
     * Initialise a new game and set up anything that needs to be done at the start
     */
    public void initialiseGame() {
        logger.info("Initialising game");
        this.score.set(0);
        this.level.set(0);
        this.lives.set(3);
        this.multiplier.set(1);
        this.nextPiece = this.spawnPiece();
        this.nextPiece();
        this.setScores();
    }

    /**
     * Spawns in a random piece of random rotation
     * @return The current gamepiece
     */
    public GamePiece spawnPiece() {
        //getting a random block
        Random rand = new Random();
        int pieceNum = rand.nextInt(15);
        int rotation = rand.nextInt(3);
        GamePiece currentPiece = GamePiece.createPiece(pieceNum, rotation);
        logger.info("Spawning piece: {}", currentPiece);
        System.out.println(Arrays.deepToString(currentPiece.getBlocks()));
        return currentPiece;
    }

    /**
     * Swaps the current nextPiece into currentPiece and fetches a new piece for nextPiece
     */
    public void nextPiece() {
        this.currentPiece = this.nextPiece;
        this.nextPiece = spawnPiece();
        if (this.NextPieceListener != null) {
            this.NextPieceListener.nextPiece(this.currentPiece);
        }
    }

    /**
     * Handle what should happen when a particular block is clicked
     *
     * @param gameBlock the block that was clicked
     * @return whether a block has been placed or not
     */
    public boolean blockClicked(GameBlock gameBlock) {
        //Get the position of this block
        int x = gameBlock.getX();
        int y = gameBlock.getY();


        if (grid.playPiece(currentPiece, x, y)) {
            Multimedia.playSound("teaPour.mp3");
            nextPiece();
            afterPiece();
            return true;
        } else {
            Multimedia.playSound("fail.wav");
            return false;
        }

    }

    /**
     * Clear rows and columns, add score and multiplier and calculate current level
     */
    public void afterPiece() {
        List<Integer> columnBuffer = new ArrayList<>();
        List<Integer> rowBuffer = new ArrayList<>();
        HashSet<GameBlockCoordinate> clearBlocks = new HashSet<>();
        for (var x = 0; x < cols; x++) {
            var counter = 0;
            for (var y = 0; y < rows; y++) {
                if (grid.get(x, y) == 0) break;
                counter++;
            }
            if (counter == rows) {
                columnBuffer.add(x);
                for (var y = 0; y < rows; y++) {
                    clearBlocks.add(new GameBlockCoordinate(x, y));
                }
            }
        }
        for (var y = 0; y < rows; y++) {
            var counter = 0;
            for (var x = 0; x < cols; x++) {
                if (grid.get(x, y) == 0) break;
                counter++;
            }
            if (counter == cols) {
                rowBuffer.add(y);
                for (var x = 0; x < cols; x++) {
                    clearBlocks.add(new GameBlockCoordinate(x, y));
                }
            }
        }
        clearColumns(columnBuffer);
        clearRows(rowBuffer);
        if (columnBuffer.size() == 0 && rowBuffer.size() == 0) {    //resets multiplier if no rows or cols cleared
            logger.info("Reset multiplier to 1");
            this.multiplier.set(1);
        } else {
            int linesCleared = columnBuffer.size() + rowBuffer.size();
            logger.info("Score calculated as: " + linesCleared + " * " + clearBlocks.size() + " * 10 * " + this.multiplier.get());
            this.setScore(linesCleared * clearBlocks.size() * 10 * this.multiplier.get());
            this.multiplier.set(this.multiplier.add(1).get());
            this.level.set(Math.floorDiv(this.score.get(), 1000));
            if (this.blocksClearedListener != null) {
                this.blocksClearedListener.blocksCleared(clearBlocks);
            }
            ChallengeScene.setScore(this.getScore());
        }
    }


    /**
     * clears columns that are stored in a column buffer
     */
    public void clearColumns(List<Integer> columnBuffer) {
        for (Integer column: columnBuffer) {
            for (var y = 0; y < cols; y++) {
                grid.set(column,y, 0);
            }

            logger.info(columnBuffer.size()+" columns cleared");
        }
    }

    /**
     * clears rows that are stored in a row buffer
     */
    public void clearRows(List<Integer> rowBuffer) {
        for (Integer row: rowBuffer) {
            for (var x = 0; x < rows; x++) {
                grid.set(x,row, 0);
            }
            logger.info(rowBuffer.size()+" rows cleared");
        }
    }




    /**
     * Get the grid model inside this game representing the game state of the board
     * @return game grid model
     */
    public Grid getGrid() {
        return grid;
    }

    /**
     * Get the number of columns in this game
     * @return number of columns
     */
    public int getCols() {
        return cols;
    }

    /**
     * Get the number of rows in this game
     * @return number of rows
     */
    public int getRows() {
        return rows;
    }
    /**
     * Get the current score
     * @return score
     */
    public SimpleIntegerProperty getScore() {
        return this.scoreProperty();
    }

    /**
     * Get the current score in int form
     * @return score
     */
    public int getScoreInt() {
        return this.scoreProperty().get();
    }

    /**
     * Adds a set score to the current score
     * @param scoreToAdd the score that's added to the current score
     */
    public void setScore(int scoreToAdd) {
        this.score.set(this.score.add(scoreToAdd).get());
    }

    /**
     * Gets the score as a SimpleIntegerProperty
     * @return score
     */
    public SimpleIntegerProperty scoreProperty() {
        return this.score;
    }

    /**
     * Gets the number of lives left as an IntegerProperty
     * @return lives
     */
    public IntegerProperty livesProperty() {
        return this.lives;
    }

    /**
     * Gets the level as an IntegerProperty
     * @return level
     */
    public IntegerProperty levelProperty() {
        return this.level;
    }

    /**
     * Alerts the NextPieceListener that there is a next piece to be set
     * @param listener acts as a join
     */
    public void setNextPiece(NextPieceListener listener) {
        this.NextPieceListener = listener;
    }

    /**
     * Gets the next piece that is queued up
     * @return next piece
     */
    public GamePiece getNextPiece() {
        return this.nextPiece;
    }

    /**
     * Stops the game and shuts down the window
     */
    public void stopGame() {
        logger.info("Game shut down");
        this.executor.shutdownNow();
    }

    /**
     * Gets the current piece
     * @return current piece
     */
    public GamePiece getCurrentPiece() {
        return this.currentPiece;
    }

    /**
     * Rotates the current piece
     * @param rotations the number of 90 degree clockwise turns performed
     */
    public void rotatePiece(int rotations){
        this.currentPiece.rotate(rotations);
    }

    /**
     * Swaps the current piece and the next piece in line
     */
    public void swapPiece() {
        GamePiece temp = this.currentPiece;
        this.currentPiece = this.nextPiece;
        this.nextPiece = temp;
    }

    /**
     * Alerts the BlocksClearedListener that there have been blocks cleared
     * @param listener acts as a join
     */
    public void setOnBlocksCleared(BlocksClearedListener listener) {
        this.blocksClearedListener = listener;
    }

    /**
     * Gets the amount of time that the game loop plays for
     * @return time in ms that the loop will go on for
     */
    public int getTimerDelay() {
        return Math.max(2500, 12000 - 500 * this.level.get());
    }

    /**
     * Restarts the game loop so no lives are lost
     */
    public void restartGameLoop() {
        this.nextLoop.cancel(false);
        this.startGameLoop();
    }

    /**
     * take away a life, set multiplier to one and fetch the next piece
     */
    public void gameLoop() {
        logger.info("Game looped");
        this.loseLife();
        this.multiplier.set(1);
        this.nextPiece();
        int nextRun = this.getTimerDelay();
        if (this.gameLoopListener != null) {
            this.gameLoopListener.gameLoop(nextRun);
        }

        this.nextLoop = this.executor.schedule(this::gameLoop, (long)nextRun, TimeUnit.MILLISECONDS);

    }

    /**
     * Subtracts a life from the total amount of lives
     * If there are less than 0 lives, game is ended
     */
    private void loseLife() {
        Multimedia.playSound("lifelose.wav");
        if (this.lives.get() > 0) {
            this.lives.set((this.lives.subtract(1).get()));
            logger.info("lives set to {}", this.lives.get());
        } else {
            this.gameEnd();
        }

    }

    /**
     * starts off the game loop
     */
    public void startGameLoop() {
        logger.info("Started game loop");
        this.nextLoop = this.executor.schedule(this::gameLoop, (long)this.getTimerDelay(), TimeUnit.MILLISECONDS);
        if (this.gameLoopListener != null) {
            this.gameLoopListener.gameLoop(this.getTimerDelay());
        }

    }

    /**
     * Alerts the GameLoopListener that there has been another game loop
     * @param listener acts as a join
     */
    public void setOnGameLoop(GameLoopListener listener) {
        this.gameLoopListener = listener;
    }

    /**
     * Informs the GameEndListener that the game has ended
     */
    public void gameEnd() {
        logger.info("Game ended");
        if (this.gameEndListener != null) {
            Platform.runLater(() -> {
                this.gameEndListener.gameEnd();
            });
        }
    }

    /**
     * Alerts GameEndListener that the game has ended
     * @param listener acts as a join
     */
    public void setOnGameEnd(GameEndListener listener) {
        this.gameEndListener = listener;
    }

    /**
     * returns the user's name as a StringProperty
     * @return the user's inputted name
     */
    public StringProperty nameProperty() {
        return this.name;
    }

    /**
     * Returns an Arraylist of all the scores from the score file
     * @return scores as an ArrayList of Pairs
     */
    public ArrayList<Pair<String, Integer>> getScores() {
        return this.scores;
    }

    /**
     * Reads the scores file and saves the scores to a class variable
     */
    public void setScores(){
        this.scores = ScoresList.readscores();
    }
}
