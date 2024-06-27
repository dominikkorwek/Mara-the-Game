package KeyEventHandlers;

import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;

public class KeyMovingHandler implements EventHandler<KeyEvent> {

    private final int[] moveVector = {0,0};

    @Override
    public void handle(KeyEvent e) {
        if (e.getEventType() == KeyEvent.KEY_PRESSED)
            switch (e.getCode()){
                case W:  moveVector[0] = 1; break;
                case S: moveVector[0] = -1; break;
                case A: moveVector[1] = 1; break;
                case D: moveVector[1] = -1; break;
            }
        else if (e.getEventType() == KeyEvent.KEY_RELEASED)
            switch (e.getCode()){
                case W , S:  moveVector[0] = 0; break;
                case A , D: moveVector[1] = 0; break;
            }
    }

    /**MoveVector is an Array {y,x} where y is Y_AXIS,
     * x is X_AXIS. 0 is when not moving, 1 when is moving in AXIS's
     * direction, -1 when moving backward
     *
     * @return int[] =  {y,x};
     */
    public int[] getMoveVector() {
        return moveVector;
    }
}


