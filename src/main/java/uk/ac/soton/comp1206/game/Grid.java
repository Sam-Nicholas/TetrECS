package uk.ac.soton.comp1206.game;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Grid is a model which holds the state of a game board. It is made up of a set of Integer values arranged in a 2D
 * arrow, with rows and columns.
 *
 * Each value inside the Grid is an IntegerProperty can be bound to enable modification and display of the contents of
 * the grid.
 *
 * The Grid contains functions related to modifying the model, for example, placing a piece inside the grid.
 *
 * The Grid should be linked to a GameBoard for it's display.
 */
public class Grid {

    private static final Logger logger = LogManager.getLogger(Grid.class);

    /**
     * The number of columns in this grid
     */
    private final int cols;

    /**
     * The number of rows in this grid
     */
    private final int rows;

    /**
     * The grid is a 2D arrow with rows and columns of SimpleIntegerProperties.
     */
    private final SimpleIntegerProperty[][] grid;

    /**
     * Create a new Grid with the specified number of columns and rows and initialise them
     * @param cols number of columns
     * @param rows number of rows
     */
    public Grid(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;

        //Create the grid itself
        grid = new SimpleIntegerProperty[cols][rows];

        //Add a SimpleIntegerProperty to every block in the grid
        for(var y = 0; y < rows; y++) {
            for(var x = 0; x < cols; x++) {
                grid[x][y] = new SimpleIntegerProperty(0);
            }
        }
    }

    /**
     * Takes a GamePiece with a given x and y of the grid and returns true or false depending on if the piece can be played.
     * @param gamePiece the object of the block being placed
     * @param X_coordinate x coordinate of the centre of the block on the grid
     * @param Y_coordinate y coordinate of the centre of the block on the grid
     * @return the boolean answer of whether the block can be placed on the grid
     */
    public boolean canPlayPiece(GamePiece gamePiece, int X_coordinate, int Y_coordinate) {
        X_coordinate -= 1;
        Y_coordinate -= 1;
        int[][] blocks = gamePiece.getBlocks();
        for (int x = 0; x < blocks.length; x++) {
            for (int y = 0; y < blocks[x].length; y++) {
                int value = blocks[x][y];
                if (value != 0) {
                    int gridValue = get(x + X_coordinate, y + Y_coordinate);
                    if (gridValue != 0) {
                        logger.info("Can't play piece");
                        return false;
                    }
                }
            }
        }
        logger.info("Can play piece");
        return true;
    }

    /**
     * Takes a GamePiece with a given x and y of the grid and returns true or false depending on if the piece has been played.
     * @param gamepiece the object of the block being placed
     * @param X_coordinate x coordinate of the centre of the block on the grid
     * @param Y_coordinate y coordinate of the centre of the block on the grid
     * @return the boolean answer of whether the block has be placed on the grid
     */
    public boolean playPiece(GamePiece gamepiece, int X_coordinate, int Y_coordinate) {
        if (!canPlayPiece(gamepiece, X_coordinate, Y_coordinate)) return false;
        X_coordinate -= 1;
        Y_coordinate -= 1;
        int[][] blocks = gamepiece.getBlocks();
        for (int x = 0; x < blocks.length; x++) {
            for (int y = 0; y < blocks[x].length; y++) {
                int value = blocks[x][y];
                if (value == 0) continue;
                set (x + X_coordinate, y + Y_coordinate, value);
            }
        }
        logger.info("Piece played");
        return true;
    }

    /**
     * Get the Integer property contained inside the grid at a given row and column index. Can be used for binding.
     * @param x column
     * @param y row
     * @return the IntegerProperty at the given x and y in this grid
     */
    public IntegerProperty getGridProperty(int x, int y) {
        return grid[x][y];
    }

    /**
     * Update the value at the given x and y index within the grid
     * @param x column
     * @param y row
     * @param value the new value
     */
    public void set(int x, int y, int value) {
        grid[x][y].set(value);
    }

    /**
     * Get the value represented at the given x and y index within the grid
     * @param x column
     * @param y row
     * @return the value
     */
    public int get(int x, int y) {
        try {
            //Get the value held in the property at the x and y index provided
            return grid[x][y].get();
        } catch (ArrayIndexOutOfBoundsException e) {
            //No such index
            return -1;
        }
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
     * Clear the grid of all blocks
     */
    public void clearGrid() {
        for(int y = 0; y < this.rows; ++y) {
            for(int x = 0; x < this.cols; ++x) {
                this.grid[x][y].set(0);
            }
        }
    }
}
