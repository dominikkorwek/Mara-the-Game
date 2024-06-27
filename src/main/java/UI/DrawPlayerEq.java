package UI;

import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import org.example.gra.GameScene;

public class DrawPlayerEq extends DrawInventory{
    private final DrawStats drawStats;

    public DrawPlayerEq(GraphicsContext g, GameScene scene) {
        super(g,12,1, 7, 10);
        setEntity(scene.getPlayer());
        drawStats = new DrawStats(g,scene);
    }

    @Override
    public void draw() {
        super.draw();
        drawStats.draw();
    }

    @Override
    public void use() {
        PickableObject o = inv.get(Y*6 + X);
        o.uponUse();
    }
}
