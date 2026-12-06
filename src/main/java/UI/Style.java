package UI;

import enums.FontEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public final class Style {
    public static final Color PANEL = Color.rgb(26, 24, 40, 0.96);
    public static final Color SLOT_FILL = Color.rgb(52, 48, 76);
    public static final Color SLOT_EDGE = Color.rgb(96, 90, 130);
    public static final Color SELECTED_FILL = Color.rgb(92, 78, 60);
    public static final Color ACCENT = Color.rgb(250, 208, 80);
    public static final Color TEXT = Color.rgb(244, 240, 228);
    public static final Color MUTED = Color.rgb(160, 156, 188);
    public static final Color DANGER = Color.rgb(238, 96, 96);

    public static final Font TITLE = load(56);
    public static final Font TITLE_HUGE = load(104);
    public static final Font BUTTON = load(36);
    public static final Font BODY = load(28);
    public static final Font HINT = load(22);

    private static final int WIDTH = Resolutions.Width.getValue();
    private static final int HEIGHT = Resolutions.Height.getValue();

    private Style() {
    }

    public static double textWidth(String text, Font font) {
        return Draw.textWidth(text, font);
    }

    private static Font load(int size) {
        return Font.loadFont(Style.class.getResourceAsStream(FontEnum.Pixel.getValue()), size);
    }

    public static void dim(GraphicsContext g, Color color) {
        g.setFill(color);
        g.fillRect(0, 0, WIDTH, HEIGHT);
    }

    public static void panel(GraphicsContext g, int x, int y, int w, int h, Color edge) {
        g.setFill(PANEL);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setStroke(edge);
        g.setLineWidth(3);
        g.strokeRoundRect(x + 1.5, y + 1.5, w - 3, h - 3, 18, 18);
    }

    public static void centered(GraphicsContext g, String text, Font font, Color color, double centerX, double baseline) {
        g.setFont(font);
        g.setFill(color);
        g.fillText(text, centerX - Draw.textWidth(text, font)/2, baseline);
    }

    public static void divider(GraphicsContext g, int x1, int x2, int y) {
        g.setStroke(SLOT_EDGE);
        g.setLineWidth(2);
        g.strokeLine(x1, y, x2, y);
    }

    public static void button(GraphicsContext g, int x, int y, int w, int h, String label, boolean selected) {
        g.setFill(selected ? SELECTED_FILL : SLOT_FILL);
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setStroke(selected ? ACCENT : SLOT_EDGE);
        g.setLineWidth(selected ? 3 : 1.5);
        g.strokeRoundRect(x, y, w, h, 12, 12);
        centered(g, label, BUTTON, selected ? ACCENT : TEXT, x + w/2.0, y + h/2.0 + 10);
    }

    public static int keycap(GraphicsContext g, int x, int y, String label) {
        int w = Math.max(40, (int) Draw.textWidth(label, BODY) + 24), h = 36;
        g.setFill(Color.rgb(30, 28, 46));
        g.fillRoundRect(x, y + 4, w, h, 8, 8);
        g.setFill(SLOT_FILL);
        g.fillRoundRect(x, y, w, h, 8, 8);
        g.setStroke(SLOT_EDGE);
        g.setLineWidth(1.5);
        g.strokeRoundRect(x, y, w, h, 8, 8);
        centered(g, label, BODY, TEXT, x + w/2.0, y + 27);
        return w;
    }
}
