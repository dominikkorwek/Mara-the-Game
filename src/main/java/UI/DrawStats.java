package UI;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.gra.GameScene;

public class DrawStats {
    private static final int X = 48, Y = 48, W = 312, H = 296;

    private final DrawInventory style;
    private final GraphicsContext g;
    private final GameScene scene;
    private final Image heart = Coordinate.setupPNG("objects/health");
    private final Image halfHeart = Coordinate.setupPNG("objects/half_health");
    private final Image mana = Coordinate.setupPNG("objects/mana");
    private final Image coin = Coordinate.setupPNG("objects/coin");

    DrawStats(DrawInventory style, GraphicsContext g, GameScene scene) {
        this.style = style;
        this.g = g;
        this.scene = scene;
    }

    void draw() {
        Player player = scene.getPlayer();
        style.drawPanel(X, Y, W, H, "MARA");

        int row = Y + 78;
        label("HP", row);
        for (int i = 0; i < (player.getMaxHealth() + 1)/2; i++) {
            int left = player.getHealth() - i*2;
            if (left <= 0) g.setGlobalAlpha(0.2);
            icon(left == 1 ? halfHeart : heart, i, row);
            g.setGlobalAlpha(1);
        }

        row += 40;
        label("MANA", row);
        for (int i = 0; i < player.getMaxMana(); i++) {
            if (i >= player.getMana()) g.setGlobalAlpha(0.2);
            icon(mana, i, row);
            g.setGlobalAlpha(1);
        }

        row += 40;
        label("SPEED", row);
        value(String.valueOf(player.getSpeed()), row);

        row += 40;
        label("COINS", row);
        icon(coin, 0, row);
        g.setFont(style.bodyFont);
        g.setFill(DrawInventory.TEXT);
        g.fillText(String.valueOf(player.getCoins()), X + 154, row);

        row += 52;
        label("WEAPON", row);
        g.setFill(DrawInventory.SLOT_FILL);
        g.fillRoundRect(X + 120, row - 33, DrawInventory.SLOT, DrawInventory.SLOT, 10, 10);
        g.drawImage(player.getWeapon().getImageInInventory(), X + 124, row - 29, 48, 48);
        g.setFont(style.bodyFont);
        g.setFill(DrawInventory.TEXT);
        g.fillText(player.getWeapon().getName().toUpperCase(), X + 188, row);
    }

    private void label(String text, int baseline) {
        g.setFont(style.bodyFont);
        g.setFill(DrawInventory.MUTED);
        g.fillText(text, X + DrawInventory.PADDING, baseline);
    }

    private void value(String text, int baseline) {
        g.setFont(style.bodyFont);
        g.setFill(DrawInventory.TEXT);
        g.fillText(text, X + 124, baseline);
    }

    private void icon(Image image, int index, int baseline) {
        g.drawImage(image, X + 120 + index*30, baseline - 20, 32, 32);
    }
}
