package UI;

import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import enums.FontEnum;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("preview")
public abstract class DrawInventory extends Draw implements PickOption {
    protected static final int COLS = 4;
    protected static final int SLOT = 56, GAP = 8, PADDING = 20, HEADER = 56;

    protected static final Color PANEL = Color.rgb(26, 24, 40, 0.94);
    protected static final Color SLOT_FILL = Color.rgb(52, 48, 76);
    protected static final Color SLOT_EDGE = Color.rgb(96, 90, 130);
    protected static final Color ACCENT = Color.rgb(250, 208, 80);
    protected static final Color TEXT = Color.rgb(244, 240, 228);
    protected static final Color MUTED = Color.rgb(160, 156, 188);

    protected final Font headerFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Pixel.getValue()), 36);
    protected final Font bodyFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Pixel.getValue()), 24);

    protected ArrayList<? extends PickableObject> inv = new ArrayList<>();
    protected InventoryHandling entity;
    protected int X = 0, Y = 0;

    private final String title;
    private final int panelX, panelY, panelW, panelH, visibleRows;
    private final int infoX, infoY, infoW, infoH;
    private int firstRow = 0;

    protected DrawInventory(GraphicsContext g, String title, int panelX, int panelY, int visibleRows, int footer,
                            int infoX, int infoY, int infoW, int infoH) {
        super(g);
        this.title = title;
        this.panelX = panelX;
        this.panelY = panelY;
        this.visibleRows = visibleRows;
        this.panelW = PADDING*2 + COLS*SLOT + (COLS - 1)*GAP;
        this.panelH = HEADER + visibleRows*(SLOT + GAP) + footer;
        this.infoX = infoX;
        this.infoY = infoY;
        this.infoW = infoW;
        this.infoH = infoH;
    }

    @Override
    public void draw() {
        drawGrid();
        drawInfo();
    }

    protected void drawPanel(int x, int y, int w, int h, String header) {
        g.setFill(PANEL);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setStroke(ACCENT);
        g.setLineWidth(3);
        g.strokeRoundRect(x + 1.5, y + 1.5, w - 3, h - 3, 18, 18);

        if (header != null) {
            g.setFont(headerFont);
            g.setFill(ACCENT);
            g.fillText(header, x + (w - textWidth(header, headerFont))/2, y + 34);
            g.setStroke(SLOT_EDGE);
            g.setLineWidth(2);
            g.strokeLine(x + PADDING, y + 45, x + w - PADDING, y + 45);
        }
    }

    private void drawGrid() {
        drawPanel(panelX, panelY, panelW, panelH, title);

        int selected = selectedIndex();
        for (int row = 0; row < visibleRows; row++)
            for (int col = 0; col < COLS; col++) {
                int index = (firstRow + row)*COLS + col;
                int x = panelX + PADDING + col*(SLOT + GAP);
                int y = panelY + HEADER + row*(SLOT + GAP);
                boolean isSelected = index == selected && index < inv.size();

                g.setFill(isSelected ? Color.rgb(92, 78, 60) : SLOT_FILL);
                g.fillRoundRect(x, y, SLOT, SLOT, 10, 10);
                g.setStroke(isSelected ? ACCENT : SLOT_EDGE);
                g.setLineWidth(isSelected ? 3 : 1.5);
                g.strokeRoundRect(x, y, SLOT, SLOT, 10, 10);

                if (index < inv.size())
                    g.drawImage(inv.get(index).getImage(), x + (SLOT - res)/2.0, y + (SLOT - res)/2.0, res, res);
            }
    }

    private void drawInfo() {
        drawPanel(infoX, infoY, infoW, infoH, null);
        int x = infoX + PADDING;

        if (selectedIndex() >= inv.size()) {
            g.setFont(bodyFont);
            g.setFill(MUTED);
            g.fillText("Nothing here.", x, infoY + 36);
        } else {
            PickableObject o = inv.get(selectedIndex());
            g.setFont(headerFont);
            g.setFill(ACCENT);
            g.fillText(o.getName().toUpperCase(), x, infoY + 36);

            g.setFont(bodyFont);
            g.setFill(TEXT);
            int y = infoY + 66;
            for (String line : wrap(o.getTextToShow(), bodyFont, infoW - PADDING*2)) {
                g.fillText(line, x, y);
                y += 22;
            }
        }

        g.setFont(bodyFont);
        g.setFill(MUTED);
        g.fillText(hint(), x, infoY + infoH - 16);
    }

    protected abstract String hint();

    private static List<String> wrap(String text, Font font, int maxWidth) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split("\\s+")) {
            String longer = line.isEmpty() ? word : STR."\{line} \{word}";
            if (!line.isEmpty() && textWidth(longer, font) > maxWidth) {
                lines.add(line);
                line = word;
            } else
                line = longer;
        }
        if (!line.isEmpty())
            lines.add(line);
        return lines;
    }

    protected int selectedIndex() {
        return Y * COLS + X;
    }

    private boolean change = true;
    @Override
    public void update(int[] arr) {
        inv = entity.getInventory();
        if (inv.isEmpty()) {
            X = Y = firstRow = 0;
            return;
        }

        int rows = (inv.size() + COLS - 1) / COLS;

        if (change && (arr[0] != 0 || arr[1] != 0)) {
            X = Math.floorMod(X - arr[1], COLS);
            Y = Math.floorMod(Y - arr[0], rows);
            change = false;
        }
        if (arr[0] == 0 && arr[1] == 0)
            change = true;

        if (Y >= rows)
            Y = rows - 1;
        int lastInRow = (Y == rows - 1) ? (inv.size() - 1) % COLS : COLS - 1;
        if (X > lastInRow)
            X = (arr[1] == -1) ? 0 : lastInRow;

        firstRow = Math.clamp(firstRow, Math.max(0, Y - visibleRows + 1), Y);
    }

    protected int panelX() {
        return panelX;
    }
    protected int panelBottom() {
        return panelY + panelH;
    }
    protected int panelW() {
        return panelW;
    }

    public void setEntity(InventoryHandling entity){
        this.entity = entity;
    }
}
