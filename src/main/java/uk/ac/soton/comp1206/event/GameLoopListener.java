package uk.ac.soton.comp1206.event;


/**
 * The Game Loop listener is used to handle the event when the game has been looped. It passes the
 * number of ms that the next loop ts for
 */
public interface GameLoopListener {

    /**
     * Handle the gameLoop event
     * @param loop the time for the game loop
     */
    void gameLoop(int loop);
}
