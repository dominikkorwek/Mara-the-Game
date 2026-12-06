package CoordinateToDraw.Entities.Moving;

import CoordinateToDraw.Entities.Entity;
import Pathfind.Node;
import enums.DirectionEnum;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.List;

public abstract class MovingEntity extends Entity {
    private int interval = 0;

    private int pathStartCol = -1, pathStartRow, pathGoalCol, pathGoalRow;
    private int nextCol, nextRow;
    private boolean pathFound;
    private int pathAge;

    private int blockedFrames, detourFrames;
    private DirectionEnum detourDirection;

    public MovingEntity(GameScene scene, int TileX, int TileY, Rectangle colision, int speed) {
        super(scene, TileX, TileY, colision, speed);
    }

    protected void action() {
        if (random.nextInt(100) < 40) {
            return;
        }
        if (random.nextInt(100) < 50) {
            staying = true;
            return;
        }
        staying = false;
        direction = DirectionEnum.values()[random.nextInt(DirectionEnum.values().length)];
    }

    protected boolean chooseDirection() {
        return false;
    }

    protected void move() {
        boolean chasing = false;
        if (detourFrames > 0) {
            detourFrames--;
            direction = detourDirection;
            staying = false;
        }
        else if (chooseDirection())
            chasing = true;
        else {
            int MAXinterval = 40;
            if (interval++ > MAXinterval) {
                action();
                interval = 0;
            }
        }

        if (staying)
            return;

        int dx = 0, dy = 0;
        switch (direction) {
            case DirectionEnum.DOWN -> dy = speed;
            case DirectionEnum.UP -> dy = -speed;
            case DirectionEnum.LEFT -> dx = -speed;
            case DirectionEnum.RIGHT -> dx = speed;
        }

        if (tryMove(dx, dy)) {
            blockedFrames = 0;
            return;
        }
        staying = true;
        if (chasing && ++blockedFrames >= 8) {
            blockedFrames = 0;
            detourFrames = 16;
            boolean side = random.nextBoolean();
            if (direction == DirectionEnum.UP || direction == DirectionEnum.DOWN)
                detourDirection = side ? DirectionEnum.LEFT : DirectionEnum.RIGHT;
            else
                detourDirection = side ? DirectionEnum.UP : DirectionEnum.DOWN;
            pathStartCol = -1;
        }
    }

    protected boolean tryMove(int dx, int dy) {
        if (dx == 0 && dy == 0)
            return true;

        DirectionEnum facing = direction;
        direction = dx < 0 ? DirectionEnum.LEFT
                : dx > 0 ? DirectionEnum.RIGHT
                : dy < 0 ? DirectionEnum.UP
                : DirectionEnum.DOWN;

        int stepX = Integer.signum(dx), stepY = Integer.signum(dy);
        boolean moved = false;
        for (int step = Math.max(Math.abs(dx), Math.abs(dy)); step > 0 && !moved; step--) {
            worldX += stepX * step;
            worldY += stepY * step;
            colision = false;
            scene.checkTileCollision(this);
            scene.checkEntityCollision(this);

            moved = !colision;
            if (!moved) {
                worldX -= stepX * step;
                worldY -= stepY * step;
            }
        }
        colision = false;
        direction = facing;
        return moved;
    }

    protected boolean followPath(int goalCol, int goalRow) {
        int left = worldX + (int) colisionRectange.getX();
        int top = worldY + (int) colisionRectange.getY();
        int right = left + (int) colisionRectange.getWidth();
        int bottom = top + (int) colisionRectange.getHeight();

        int startCol = left / res;
        int startRow = top / res;

        if (++pathAge >= 20 || startCol != pathStartCol || startRow != pathStartRow
                || goalCol != pathGoalCol || goalRow != pathGoalRow) {
            pathAge = 0;
            pathStartCol = startCol;
            pathStartRow = startRow;
            pathGoalCol = goalCol;
            pathGoalRow = goalRow;

            List<Node> path = scene.getPathfindManager().findPath(startCol, startRow, goalCol, goalRow, this);
            pathFound = !path.isEmpty();
            if (pathFound) {
                nextCol = path.getFirst().getX();
                nextRow = path.getFirst().getY();
            }
        }
        if (!pathFound)
            return false;

        int nextX = nextCol * res;
        int nextY = nextRow * res;
        staying = false;

        if (nextCol == startCol) {
            if (right >= nextX + res) direction = DirectionEnum.LEFT;
            else direction = nextRow < startRow ? DirectionEnum.UP : DirectionEnum.DOWN;
        } else {
            if (bottom >= nextY + res) direction = DirectionEnum.UP;
            else direction = nextCol < startCol ? DirectionEnum.LEFT : DirectionEnum.RIGHT;
        }
        return true;
    }
}
