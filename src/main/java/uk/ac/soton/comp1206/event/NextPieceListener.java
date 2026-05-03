package uk.ac.soton.comp1206.event;

import uk.ac.soton.comp1206.game.GamePiece;

/**
 * The Next Piece listener is used to handle the event when the next piece is needed. It passes the
 * piece that is next to be played
 */
public interface NextPieceListener {

    /**
     * Handle a next piece event
     * @param piece the piece that is next
     */
    void nextPiece(GamePiece piece);

}
