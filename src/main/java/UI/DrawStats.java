package UI;

import CoordinateToDraw.Entities.Moving.Monsters.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.gra.GameScene;

public class DrawStats extends Draw{
    private final GameScene scene;
    public DrawStats(GraphicsContext g, GameScene scene) {
        super(g);
        this.scene = scene;
    }

    public void draw() {
        g.setFont(font);
        int x = res;
        int y = res;
        int w = res * 5;
        int h = res * 7;
        drawWindow(x, y, w, h);
        g.setFill(Color.WHITE);

        Player player = scene.getPlayer();
        x += res / 2;
        y += res;
        g.fillText(STR."HP: \{player.getHealth()}/\{player.getMaxHealth()}", x, y);
        y += res / 2;
        g.fillText(STR."Mana: \{player.getMana()}/\{player.getMaxMana()}", x, y);
        y += res / 2;
        g.fillText(STR."Speed: \{player.getSpeed()}", x, y);
        y += res / 2;
        g.fillText(STR."Money: \{player.getCoins()}", x, y);
        y += res / 2;
        g.fillText(STR."Current Weapon: \{player.getWeapon().getName()}", x, y);
        y += res / 2;
        g.drawImage(player.getWeapon().getImageInInventory(), x, y, res, res);
    }

}
