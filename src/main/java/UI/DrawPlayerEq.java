package UI;

import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import javafx.scene.canvas.GraphicsContext;
import org.example.gra.GameScene;

public class DrawPlayerEq extends DrawInventory{
    private final DrawStats drawStats;

    public DrawPlayerEq(GraphicsContext g, GameScene scene) {
        super(g, "INVENTORY", 624, 48, 6, 20,
                48, 360, 312, 168);
        setEntity(scene.getPlayer());
        drawStats = new DrawStats(this, g, scene);
    }

    @Override
    public void draw() {
        super.draw();
        drawStats.draw();
    }

    @Override
    protected String hint() {
        return "E - use     ESC - close";
    }

    @Override
    public void use() {
        if (selectedIndex() >= inv.size())
            return;
        PickableObject o = inv.get(selectedIndex());
        o.uponUse();
    }
}
