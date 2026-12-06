package CoordinateToDraw.Weapons;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class DemonSpear extends Weapon {
    private static final double SIZE = 110;
    private static final double REACH = 46;

    public DemonSpear(Monster entity, GameScene scene) {
        super(entity, scene, 2, "Demon Spear", 22);
    }

    @Override
    protected void getImages() {
        up = down = left = right = setupPNG("Weapons/DemonSpearUp");
        imageInInventory = up;
    }

    @Override
    protected void setDirection() {
        int bx = entity.getWorldX(), by = entity.getWorldY();
        switch (entity.getDirection()) {
            case LEFT -> {
                worldX = bx - 82; worldY = by + 39;
                colisionRectange = new Rectangle(0, 0, 120, 44);
            }
            case RIGHT -> {
                worldX = bx + 58; worldY = by + 39;
                colisionRectange = new Rectangle(0, 0, 120, 44);
            }
            case UP -> {
                worldX = bx + 26; worldY = by - 70;
                colisionRectange = new Rectangle(0, 0, 44, 120);
            }
            case DOWN -> {
                worldX = bx + 26; worldY = by + 70;
                colisionRectange = new Rectangle(0, 0, 44, 120);
            }
        }
    }

    @Override
    public void draw(GraphicsContext g) {
        double facing = switch (entity.getDirection()) {
            case UP -> 0;
            case RIGHT -> 90;
            case DOWN -> 180;
            case LEFT -> -90;
        };
        double p = progress();
        double ext = Math.sin(Math.PI * p) * REACH;
        double px = entity.getWorldX() - scene.getScreenX() + 48;
        double py = entity.getWorldY() - scene.getScreenY() + 61;

        g.save();
        g.translate(px, py);
        g.rotate(facing);
        g.drawImage(up, -SIZE / 2, -(SIZE + 16 + ext), SIZE, SIZE);
        g.restore();
    }
}
