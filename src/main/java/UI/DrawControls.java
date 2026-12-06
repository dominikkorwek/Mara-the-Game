package UI;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class DrawControls extends Draw{
    private static final String[][] CONTROLS = {
            {"MOVE",             "W", "A", "S", "D"},
            {"ATTACK",           "SPACE"},
            {"FIREBALL",         "Q"},
            {"TALK",             "F"},
            {"INVENTORY",        "E"},
            {"SELECT / NEXT",    "E"},
            {"PAUSE / BACK",     "ESC"},
    };

    private static final int W = 560, H = 480, Y = 48;

    public DrawControls(GraphicsContext g) {
        super(g);
    }

    @Override
    public void draw() {
        int x = halfScreenX - W/2;
        Style.dim(g, Color.rgb(8, 6, 16, 0.62));
        Style.panel(g, x, Y, W, H, Style.ACCENT);
        Style.centered(g, "CONTROLS", Style.TITLE, Style.ACCENT, halfScreenX, Y + 72);
        Style.divider(g, x + 24, x + W - 24, Y + 94);

        int rowY = Y + 122;
        for (String[] row : CONTROLS) {
            g.setFont(Style.BUTTON);
            g.setFill(Style.TEXT);
            g.fillText(row[0], x + 36, rowY + 30);

            int total = -6;
            for (int i = 1; i < row.length; i++)
                total += Math.max(40, (int) textWidth(row[i], Style.BODY) + 24) + 6;
            int keyX = x + W - 36 - total;
            for (int i = 1; i < row.length; i++)
                keyX += Style.keycap(g, keyX, rowY, row[i]) + 6;
            rowY += 46;
        }

        Style.centered(g, "E / ESC  BACK", Style.HINT, Style.MUTED, halfScreenX, Y + H - 20);
    }
}
