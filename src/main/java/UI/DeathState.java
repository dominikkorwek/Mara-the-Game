package UI;

import CoordinateToDraw.Coordinate;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.gra.SceneHandler;

public class DeathState extends Draw implements PickOption{
    private static final int PANEL_W = 440, PANEL_H = 400, PANEL_Y = 88;

    private int option = 0;
    private final String[] text = {"RETRY","EXIT"};
    private final Image emptyMask = Coordinate.setupPNG("HUD/mask_empty");

    public DeathState(GraphicsContext g) {
        super(g);
    }

    @Override
    public void draw() {
        int x = halfScreenX - PANEL_W/2;
        Style.dim(g, Color.rgb(40, 0, 8, 0.7));
        Style.panel(g, x, PANEL_Y, PANEL_W, PANEL_H, Style.DANGER);

        g.drawImage(emptyMask, halfScreenX - 45, PANEL_Y + 26, 90, 90);
        Style.centered(g, "GAME OVER", Style.TITLE, Style.DANGER, halfScreenX, PANEL_Y + 170);
        Style.centered(g, "Mara needs a nap. She'll land on her feet.", Style.HINT, Style.MUTED, halfScreenX, PANEL_Y + 204);

        int w = 320, h = 58, bx = halfScreenX - w/2, by = PANEL_Y + 236;
        for (int i = 0; i < text.length; i++) {
            Style.button(g, bx, by, w, h, text[i], option == i);
            by += h + 14;
        }
    }

    private boolean change = true;
    @Override
    public void update(int[] arr) {
        if (change) {
            option = (text.length + option - arr[0]) % text.length;
            change = false;
        }
        if (arr[0] == 0)
            change = true;
    }

    @Override
    public void use() {
        SceneHandler sc = SceneHandler.getInstance();
        switch (option){
            case 0 -> sc.changeToPlay();
            case 1 -> sc.changeToMainMenu();
        }
    }
}
