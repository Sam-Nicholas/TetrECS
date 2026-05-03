package uk.ac.soton.comp1206.component;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.animation.AnimationTimer;

/**
 * The Visual User Interface component representing a single block in the grid.
 *
 * Extends Canvas and is responsible for drawing itself.
 *
 * Displays an empty square (when the value is 0) or a coloured square depending on value.
 *
 * The GameBlock value should be bound to a corresponding block in the Grid model.
 */
public class GameBlock extends Canvas {

    private static final Logger logger = LogManager.getLogger(GameBlock.class);

    /**
     * The set of colours for different pieces
     */
    public static final Color[] Colours = {
            Color.color(0, 0, 0, 0),
            Color.color(0.459, 0.4, 0.318, 1),
            Color.color(0.902, 0.639, 0.471, 1),
            Color.color(0.878, 0.357, 0.227, 1),
            Color.color(0.91, 0.875, 0.4, 1),
            Color.color(0.902, 0.949, 0.706, 1),
            Color.color(0.671, 0.812, 0.541, 1),
            Color.color(0.412, 0.78, 0.773, 1),
            Color.color(0.576, 0.514, 0.651, 1),
            Color.color(1, 0.663, 0.976, 1),
            Color.color(0.541, 0.208, 0.341, 1),
            Color.color(0.322, 0.31, 0.49, 1),
            Color.color(0.176, 0.702, 0.612, 1),
            Color.color(1, 0.871, 0.776, 1),
            Color.color(0.255, 0.498, 0.702, 1),
            Color.color(0.384, 0.58, 0.357, 1)
    };

    /**
     * The gameboard
     */
    private final GameBoard gameBoard;

    /**
     * the width of the window
     */
    private final double width;

    /**
     * the height of the window
     */
    private final double height;

    /**
     * The column this block exists as in the grid
     */
    private final int x;

    /**
     * The row this block exists as in the grid
     */
    private final int y;

    /**
     * The value of this block (0 = empty, otherwise specifies the colour to render as)
     */
    private final IntegerProperty value = new SimpleIntegerProperty(0);

    /**
     * whether the block is the centre of the piece or not
     */
    protected boolean centre = false;

    /**
     * Whether the piece is set to hover or not
     */
    private boolean hover;

    /**
     * A timer for fading out
     */
    private FadeOutTimer timer;

    /**
     * The colour of blocks
     */
    public Color colour;

    /**
     * Create a new single Game Block
     * @param gameBoard the board this block belongs to
     * @param x the column the block exists in
     * @param y the row the block exists in
     * @param width the width of the canvas to render
     * @param height the height of the canvas to render
     */
    public GameBlock(GameBoard gameBoard, int x, int y, double width, double height) {
        this.gameBoard = gameBoard;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;

        //A canvas needs a fixed width and height
        setWidth(width);
        setHeight(height);

        //Do an initial paint
        paint();

        //When the value property is updated, call the internal updateValue method
        value.addListener(this::updateValue);
    }

    /**
     * When the value of this block is updated,
     * @param observable what was updated
     * @param oldValue the old value
     * @param newValue the new value
     */
    private void updateValue(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
        this.paint();
    }

    /**
     * Handle painting of the block canvas
     */
    public void paint() {
        //If the block is empty, paint as empty
        if(value.get() == 0) {
            this.paintEmpty();
        } else {
            //If the block is not empty, paint with the colour represented by the value
            this.paintColor(Colours[this.value.get()]);
        }

        if (this.centre) {
            this.paintCentre();
        }

        if (this.hover) {
            this.paintHover();
        }
    }

    /**
     * Paint the block that is displayed when you hover over a block
     */
    private void paintHover() {
        var gc = getGraphicsContext2D();
        gc.setFill(Color.color(0.9, 0.9, 0.9, 0.7));
        gc.fillRect(0, 0, this.width, this.height);
    }

    /**
     * Paint this canvas empty
     */
    void paintEmpty() {
        var gc = getGraphicsContext2D();

        //Clear
        gc.clearRect(0,0,width,height);

        //saucer
        gc.setFill(Color.WHITE);
        gc.fillRect(width/10,width/10, (width-(width/5)), (height-(height/5)));

        //saucer detail
        gc.setStroke(Color.color(0.1, 0.1, 0.1, 1));
        gc.strokeRect(width/4,width/4,width/2,height/2);

        //Border
        gc.setStroke(Color.color(0.5176, 0.3607, 0.3176, 0.8));
        gc.strokeRect(0,0,width,height);
    }

    /**
     * Setting the block as the centre of a piece
     * @param isCentre whether the block is the centre
     */
    public void setCentre(boolean isCentre) {
        this.centre = isCentre;
        this.paint();
    }

    /**
     * Painting a circle on the centre of the block
     */
    public void paintCentre() {
        var gc = getGraphicsContext2D();
        gc.setFill(Color.color(1.0, 1.0, 1.0, 0.5));
        gc.fillOval(this.width / 4.0, this.height / 4.0, this.width / 2.0, this.height / 2.0);
    }

    /**
     * Paint this canvas with the given colour
     * @param colour the colour to paint
     */
    private void paintColor(Color colour) {
        var gc = getGraphicsContext2D();
        this.colour = colour;

        //Clear
        gc.clearRect(0,0,width,height);

        //saucer
        gc.setFill(Color.WHITE);
        gc.fillRect(width/10,width/10, (width-(width/5)), (height-(height/5)));

        //saucer detail
        gc.setStroke(Color.color(0.1, 0.1, 0.1, 1));
        gc.strokeRect(width/4,width/4,width/2,height/2);

        //cup
        gc.setFill(Color.color(1,1,1,1));
        gc.fillOval(this.width / 15, this.height / 15, this.width / 1.15, this.height / 1.15);
        gc.setStroke(Color.BLACK);
        gc.strokeOval(this.width / 15, this.height / 15, this.width / 1.15, this.height / 1.15);

        //liquid
        gc.setFill(colour);
        gc.fillOval(this.width / 7.5, this.height / 7.5, this.width / 1.35, this.height / 1.35);
        gc.setStroke(Color.color(0.5176, 0.3607, 0.3176, 0.8));
        gc.strokeRect(0,0,width,height);
    }

    /**
     * Get the column of this block
     * @return column number
     */
    public int getX() {
        return x;
    }

    /**
     * Get the row of this block
     * @return row number
     */
    public int getY() {
        return y;
    }

    /**
     * Get the current value held by this block, representing it's colour
     * @return value
     */
    public int getValue() {
        return this.value.get();
    }

    /**
     * Bind the value of this block to another property. Used to link the visual block to a corresponding block in the Grid.
     * @param input property to bind the value to
     */
    public void bind(ObservableValue<? extends Number> input) {
        this.value.bind(input);
    }

    /**
     * Setting the block as empty
     */
    public void removeBlock() {
        this.paintEmpty();
    }

    /**
     * Setting the block as hovering
     * @param hover whether the block is hovering
     */
    public void toggleHover(boolean hover) {
        this.hover = hover;
        this.paint();
    }

    /**
     * starting the process of fading out a cleared row
     */
    public void fadeOut() {
        this.timer = new FadeOutTimer();
        this.timer.start();
    }

    /**
     * Fades out blocks that are cleared in a row
     */
    public class FadeOutTimer extends AnimationTimer {

        /**
         * The opacity of the block
         */
        double opacity = 1.0;

        /**
         * to determine how small the liquid blob should become
         */
        double counter = 0;

        public FadeOutTimer() {
        }

        /**
         * runs the fadeout method
         * @param now the time
         */
        public void handle(long now) {
            this.fadeOut();
        }

        /**
         * Fades out the blocks
         */
        private void fadeOut() {
            paintEmpty();
            this.opacity -= 0.01;
            this.counter += 0.2;
            if (this.opacity <= 0.5) {
                paintEmpty();
                this.stop();
                GameBlock.this.timer = null;
            } else {
                GraphicsContext gc = GameBlock.this.getGraphicsContext2D();
                //saucer
                gc.setFill(Color.WHITE);
                gc.fillRect(width/10,width/10, (width-(width/5)), (height-(height/5)));

                //saucer detail
                gc.setStroke(Color.color(0.1, 0.1, 0.1, 1));
                gc.strokeRect(width/4,width/4,width/2,height/2);

                //cup
                gc.setFill(Color.color(1,1,1,1));
                gc.fillOval(width / 15, height / 15, width / 1.15, height / 1.15);
                gc.setStroke(Color.BLACK);
                gc.strokeOval(width / 15, height / 15, width / 1.15, height / 1.15);

                //liquid
                double blue = colour.getBlue();
                double red = colour.getRed();
                double green = colour.getGreen();
                gc.setFill(Color.color(red, green, blue, this.opacity));
                gc.fillOval(((width / 7.5)+counter), ((height / 7.5)+counter), ((width / 1.35)-(2*counter)), ((height / 1.35)-(2*counter)));
                gc.setStroke(Color.color(0.5176, 0.3607, 0.3176, 0.8));
                gc.strokeRect(0,0,width,height);
            }
        }
    }
}
