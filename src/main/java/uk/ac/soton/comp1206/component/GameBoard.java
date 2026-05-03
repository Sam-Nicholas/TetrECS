package uk.ac.soton.comp1206.component;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.event.BlockClickedListener;
import uk.ac.soton.comp1206.event.RightClickListener;
import uk.ac.soton.comp1206.game.GamePiece;
import uk.ac.soton.comp1206.game.Grid;

/**
 * A GameBoard is a visual component to represent the visual GameBoard.
 * It extends a GridPane to hold a grid of GameBlocks.
 *
 * The GameBoard can hold an internal grid of its own, for example, for displaying an upcoming block. It also is
 * linked to an external grid, for the main game board.
 *
 * The GameBoard is only a visual representation and should not contain game logic or model logic in it, which should
 * take place in the Grid.
 */
public class GameBoard extends GridPane {

    private static final Logger logger = LogManager.getLogger(GameBoard.class);

    /**
     * Number of columns in the board
     */
    private final int cols;

    /**
     * Number of rows in the board
     */
    private final int rows;

    /**
     * The visual width of the board - has to be specified due to being a Canvas
     */
    private final double width;

    /**
     * The visual height of the board - has to be specified due to being a Canvas
     */
    private final double height;

    /**
     * The grid this GameBoard represents
     */
    final Grid grid;

    /**
     * The blocks inside the grid
     */
    GameBlock[][] blocks;

    /**
     * The listener to call when a specific block is clicked
     */
    private BlockClickedListener blockClickedListener;

    /**
     * Whether the centre block should be shown
     */
    protected boolean showCentreBlock = false;

    /**
     * If the board can be interacted with
     */
    protected boolean displayOnly = false;

    /**
     * If the board can be interacted with using the keyboard
     */
    private BooleanProperty keyboard = new SimpleBooleanProperty(false);

    /**
     * For setting the block to hover
     */
    private GameBlock hover;

    /**
     * A listener for a right click
     */
    private RightClickListener onRightClick;


    /**
     * Create a new GameBoard, based off a given grid, with a visual width and height.
     * @param grid linked grid
     * @param width the visual width
     * @param height the visual height
     */
    public GameBoard(Grid grid, double width, double height) {
        this.cols = grid.getCols();
        this.rows = grid.getRows();
        this.width = width;
        this.height = height;
        this.grid = grid;

        //Build the GameBoard
        build();
    }

    /**
     * Create a new GameBoard with it's own internal grid, specifying the number of columns and rows, along with the
     * visual width and height.
     *
     * @param cols number of columns for internal grid
     * @param rows number of rows for internal grid
     * @param width the visual width
     * @param height the visual height
     */
    public GameBoard(int cols, int rows, double width, double height) {
        this.cols = cols;
        this.rows = rows;
        this.width = width;
        this.height = height;
        this.grid = new Grid(cols,rows);

        //Build the GameBoard
        build();
    }

    /**
     * Get a specific block from the GameBoard, specified by it's row and column
     * @param x column
     * @param y row
     * @return game block at the given column and row
     */
    public GameBlock getBlock(int x, int y) {
        return blocks[x][y];
    }

    /**
     * Build the GameBoard by creating a block at every x and y column and row
     */
    protected void build() {
        logger.info("Building grid: {} x {}",cols,rows);

        setMaxWidth(width);
        setMaxHeight(height);

        setGridLinesVisible(true);

        blocks = new GameBlock[cols][rows];

        for(var y = 0; y < rows; y++) {
            for (var x = 0; x < cols; x++) {
                createBlock(x,y);
            }
        }
    }

    /**
     * Create a block at the given x and y position in the GameBoard
     * @param x column
     * @param y row
     */
    protected GameBlock createBlock(int x, int y) {
        var blockWidth = width / cols;
        var blockHeight = height / rows;

        //Create a new GameBlock UI component
        GameBlock block = new GameBlock(this, x, y, blockWidth, blockHeight);

        //Add to the GridPane
        add(block,x,y);

        //Add to our block directory
        blocks[x][y] = block;

        //Link the GameBlock component to the corresponding value in the Grid
        block.bind(grid.getGridProperty(x,y));

        //Add a mouse click handler to the block to trigger GameBoard blockClicked method
        block.setOnMouseClicked((e) -> {
                    if (e.getButton() == MouseButton.PRIMARY) {
                        this.blockClicked(e, block);
                    } else {
                        this.rightClick();
                    }
                });
        block.setOnMouseEntered((e) -> {
            this.hover(block);
        });
        block.setOnMouseExited((e) -> {
            this.unhover(block);
        });

        return block;
    }

    /**
     * Notifies the right click listener that there has been a right click
     */
    private void rightClick() {
        if (this.onRightClick != null) {
            this.onRightClick.rightClick();
        }
    }

    /**
     * Set the listener to handle an event when a block is clicked
     * @param listener listener to add
     */
    public void setOnBlockClick(BlockClickedListener listener) {
        this.blockClickedListener = listener;
    }

    /**
     * Triggered when a block is clicked. Call the attached listener.
     * @param event mouse event
     * @param block block clicked on
     */
    public void blockClicked(MouseEvent event, GameBlock block) {
        if (this.blockClickedListener != null) {
            this.blockClickedListener.blockClicked(block);
            logger.info("Block clicked: {}", block);
        }
    }

    /**
     * Removes a block
     * @param block the block to remove
     */
    public void remove(GameBlock block) {
        block.removeBlock();
    }

    /**
     * Shows the centre of a block
     * @param showCentreBlock whether the centre of the block should be shown
     */
    public void showCentre(boolean showCentreBlock) {
        this.showCentreBlock = showCentreBlock;
        if (showCentreBlock) {
            if (showCentreBlock) {
                double X = Math.ceil((double)this.rows / 2.0) - 1.0;
                double Y = Math.ceil((double)this.cols / 2.0) - 1.0;
                this.blocks[(int) X][(int) Y].setCentre(true);
            }
        }
    }

    /**
     * Sets the board to display only
     * @param displayOnly whether the board should be display only
     */
    public void setDisplayOnly(boolean displayOnly) {
        this.displayOnly = displayOnly;
    }

    /**
     * Plays the next piece to the grid
     * @param nextPiece the next piece to play
     */
    public void setNext(GamePiece nextPiece) {
        this.grid.clearGrid();
        this.grid.playPiece(nextPiece, 1, 1);
    }

    /**
     * Getting whether the keyboard can be used on the board
     * @return whether the keyboard can be used on the board
     */
    public BooleanProperty keyboardProperty() {
        return this.keyboard;
    }

    /**
     * Hovers the gameblock
     * @param gameBlock the gameblock to hover
     */
    public void hover(GameBlock gameBlock) {
        if (!this.displayOnly) {
            if (this.keyboard.get() && this.hover != null) {
                this.unhover(this.hover);
            }
            this.hover = gameBlock;
            gameBlock.toggleHover(true);
        }

    }

    /**
     * Unhovers the gameblock
     * @param gameBlock the gameblock to unhover
     */
    public void unhover(GameBlock gameBlock) {
        if (!this.displayOnly) {
            gameBlock.toggleHover(false);
    }
}
    /**
     * Sets a listener to the rightClickListener interface
     * @param listener the listener
     */
    public void setOnRightClick(RightClickListener listener) {
        this.onRightClick = listener;
    }

    /**
     * Fades out a block
     * @param block the block to fade
     */
    public void fadeOut(GameBlock block) {
        block.fadeOut();
    }
}
