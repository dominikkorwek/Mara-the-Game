package UI;

import CoordinateToDraw.Coordinate;
import Sound.SoundManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.gra.GameScene;
import org.example.gra.SceneHandler;

@SuppressWarnings("preview")
public class PauseState extends Draw implements PickOption{
    private enum Screen { MAIN, MUSIC, CONTROLS }

    private final String[] text = {"MUSIC","CONTROLS","SAVE","LOAD","RETRY","EXIT"};
    private String message = "";
    private int messageFrames = 0;
    private final GameScene scene;
    private final DrawControls controls;
    private Screen screen = Screen.MAIN;
    private int option = 0;

    private boolean canMoveVertical = true;
    private boolean canMoveHorizontal = true;

    public PauseState(GraphicsContext g, GameScene scene) {
        super(g);
        this.scene = scene;
        controls = new DrawControls(g);
    }

    public void reset() {
        screen = Screen.MAIN;
        option = 0;
        messageFrames = 0;
    }

    public boolean back() {
        if (screen == Screen.MAIN)
            return false;
        screen = Screen.MAIN;
        return true;
    }

    @Override
    public void draw() {
        switch (screen) {
            case MAIN -> drawMain();
            case MUSIC -> drawMusic();
            case CONTROLS -> controls.draw();
        }
    }

    private static final int PANEL_W = 440, PANEL_H = 504;
    private final int panelX = halfScreenX - PANEL_W/2;
    private final int panelY = 62;
    private final Image paw = Coordinate.setupPNG("Weapons/PawInv");
    private final Image maskFull = Coordinate.setupPNG("HUD/mask");

    private void drawFrame(String title) {
        Style.dim(g, Color.rgb(8, 6, 16, 0.62));
        Style.panel(g, panelX, panelY, PANEL_W, PANEL_H, Style.ACCENT);

        double cx = panelX + PANEL_W/2.0;
        Style.centered(g, title, Style.TITLE, Style.ACCENT, cx, panelY + 72);
        int titleW = (int) textWidth(title, Style.TITLE);
        g.drawImage(maskFull, cx - titleW/2.0 - 70, panelY + 30, 45, 45);
        g.drawImage(maskFull, cx + titleW/2.0 + 25, panelY + 30, 45, 45);
        Style.divider(g, panelX + 24, panelX + PANEL_W - 24, panelY + 94);
    }

    private void drawHint(String hint) {
        Style.centered(g, hint, Style.HINT, Style.MUTED, panelX + PANEL_W/2.0, panelY + PANEL_H - 22);
    }

    private void drawMain() {
        drawFrame("PAUSED");

        int w = 300, h = 50, x = halfScreenX - w/2 + 20, y = panelY + 112;
        for (int i = 0; i < text.length; i++) {
            Style.button(g, x, y, w, h, text[i], option == i);
            if (option == i) {
                g.drawImage(paw, x - 54, y + 5, 48, 48);
            }
            y += h + 10;
        }
        if (messageFrames > 0) {
            messageFrames--;
            Style.centered(g, message, Style.HINT, Style.ACCENT, panelX + PANEL_W/2.0, panelY + PANEL_H - 22);
        } else
            drawHint("W / S  MOVE     E  SELECT     ESC  RESUME");
    }

    private void drawMusic() {
        drawFrame("MUSIC");
        double cx = halfScreenX;

        Style.centered(g, "VOLUME", Style.BUTTON, Style.TEXT, cx, panelY + 160);

        int volume = scene.getSoundManager().getVolumePercent();
        int filled = (int) Math.round(volume / 10.0);
        int segW = 26, gap = 6, segH = 40;
        int barX = (int) (cx - (10*segW + 9*gap)/2.0), barY = panelY + 190;
        for (int i = 0; i < 10; i++) {
            int x = barX + i*(segW + gap);
            g.setFill(i < filled ? Style.ACCENT : Style.SLOT_FILL);
            g.fillRoundRect(x, barY, segW, segH, 6, 6);
            g.setStroke(i < filled ? Color.rgb(176, 140, 40) : Style.SLOT_EDGE);
            g.setLineWidth(1.5);
            g.strokeRoundRect(x, barY, segW, segH, 6, 6);
        }

        Style.centered(g, STR."<   \{volume}%   >", Style.BUTTON, Style.ACCENT, cx, panelY + 282);
        Style.button(g, halfScreenX - 160, panelY + 322, 320, 58, "BACK", true);
        drawHint("A / D  CHANGE     E / ESC  BACK");
    }

    @Override
    public void update(int[] arr) {
        int vertical = arr[0], horizontal = arr[1];

        if (vertical == 0) canMoveVertical = true;
        if (horizontal == 0) canMoveHorizontal = true;

        if (screen == Screen.MAIN && vertical != 0 && canMoveVertical) {
            option = (text.length + option - vertical) % text.length;
            canMoveVertical = false;
        }

        if (screen == Screen.MUSIC && horizontal != 0 && canMoveHorizontal) {
            int delta = horizontal == 1 ? -SoundManager.VOLUME_STEP : SoundManager.VOLUME_STEP;
            scene.getSoundManager().changeVolume(delta);
            canMoveHorizontal = false;
        }
    }

    private void show(String text) {
        message = text;
        messageFrames = 120;
    }

    @Override
    public void use() {
        if (screen != Screen.MAIN) {
            screen = Screen.MAIN;
            return;
        }

        SceneHandler sc = SceneHandler.getInstance();
        switch (option){
            case 0 -> screen = Screen.MUSIC;
            case 1 -> screen = Screen.CONTROLS;
            case 2 -> show(Save.SaveManager.save(scene) ? "GAME SAVED" : "SAVE FAILED");
            case 3 -> {
                if (Save.SaveManager.exists()) sc.changeToPlay(true);
                else show("NO SAVE FOUND");
            }
            case 4 -> sc.changeToPlay();
            case 5 -> sc.changeToMainMenu();
        }
    }
}
