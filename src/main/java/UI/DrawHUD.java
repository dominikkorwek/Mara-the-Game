package UI;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.gra.GameScene;

public class DrawHUD extends Draw{
    private static final int SCALE = 3;
    private static final int LEFT = 10, TOP = 10;

    private static final int SOUL_X = 2, SOUL_Y = 4;
    private static final int MASK_X = 31, MASK_Y = 4, MASK_STEP = 15;
    private static final int COIN_X = 30, COIN_Y = 29;

    private final GameScene scene;
    private final Image frame = Coordinate.setupPNG("HUD/frame");
    private final Image soul = Coordinate.setupPNG("HUD/soul");
    private final Image mask = Coordinate.setupPNG("HUD/mask");
    private final Image maskHalf = Coordinate.setupPNG("HUD/mask_half");
    private final Image maskEmpty = Coordinate.setupPNG("HUD/mask_empty");
    private final Image coin = Coordinate.setupPNG("objects/coin");
    private double shownMana = -1;

    public DrawHUD(GameScene scene, GraphicsContext g) {
        super(g);
        this.scene = scene;
    }

    public void draw(){
        Player player = scene.getPlayer();
        drawAt(frame, 0, 0);
        drawSoul(player);

        int masks = (player.getMaxHealth() + 1) / 2;
        for (int i = 0; i < masks; i++) {
            int left = player.getHealth() - 2*i;
            drawAt(left >= 2 ? mask : left == 1 ? maskHalf : maskEmpty, MASK_X + i*MASK_STEP, MASK_Y);
        }

        drawCoins(player.getCoins());
    }

    private void drawSoul(Player player) {
        double target = (double) player.getMana() / player.getMaxMana();
        shownMana = shownMana < 0 ? target : shownMana + (target - shownMana) * 0.15;

        int size = (int) soul.getHeight();
        int rows = (int) Math.round(shownMana * size);
        if (rows > 0)
            g.drawImage(soul, 0, size - rows, size, rows,
                    LEFT + SOUL_X*SCALE, TOP + (SOUL_Y + size - rows)*SCALE, size*SCALE, rows*SCALE);

        g.setFill(Color.rgb(212, 236, 255, 0.55));
        double radius = size / 2.0 - 1;
        for (int i = 1; i < player.getMaxMana(); i++) {
            int line = size - i*size/player.getMaxMana();
            double dy = line - (size - 1)/2.0;
            int half = (int) Math.sqrt(Math.max(0, radius*radius - dy*dy));
            int x = (int) ((size - 1)/2.0 - half + 1);
            g.fillRect(LEFT + (SOUL_X + x)*SCALE, TOP + (SOUL_Y + line)*SCALE, (2*half - 1)*SCALE, SCALE);
        }
    }

    private void drawCoins(int coins) {
        int x = LEFT + COIN_X*SCALE, y = TOP + COIN_Y*SCALE;
        g.drawImage(coin, x, y, res, res);

        String text = String.valueOf(coins);
        g.setFont(TitleFont);
        g.setFill(Color.rgb(34, 28, 46));
        g.fillText(text, x + res + 7, y + 39);
        g.setFill(Color.rgb(250, 247, 238));
        g.fillText(text, x + res + 4, y + 36);
    }

    private void drawAt(Image image, int x, int y) {
        g.drawImage(image, LEFT + x*SCALE, TOP + y*SCALE, image.getWidth()*SCALE, image.getHeight()*SCALE);
    }

    @Override
    public void drawWindow(int x, int y, int w, int h) {
    }
}
