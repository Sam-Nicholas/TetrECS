package uk.ac.soton.comp1206.component;

/**
 * The Pieceboard is an extension of the gameboard, but it can't be interacted with using the keyboard
 */
public class PieceBoard extends GameBoard{
    protected boolean displayOnly = true;


    public PieceBoard(int cols, int rows, double width, double height) {
        super(cols, rows, width, height);
    }


}
