package uk.ac.soton.comp1206.event;

import uk.ac.soton.comp1206.component.GameBlockCoordinate;

import java.util.HashSet;

/**
 * The Block Cleared listener is used to handle the event when a block in a GameBoard is cleared. It passes the
 * GameBlocks that were cleared in the message
 */
public interface BlocksClearedListener {

    /**
     * Handle a blocks cleared event
     * @param var1 the blocks that have been cleared
     */
    void blocksCleared(HashSet<GameBlockCoordinate> var1);
}
