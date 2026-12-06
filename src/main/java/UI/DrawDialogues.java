package UI;

import enums.FontEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;

public class DrawDialogues extends Draw implements ClearData{
    private static final int X = 96, W = Resolutions.Width.getValue() - 2*X;
    private static final int H = 148, Y = Resolutions.Height.getValue() - H - 56;
    private static final int PORTRAIT = 96;

    private ArrayList<String> dialogues;
    private boolean startDialogue = false;
    private String speaker = "";
    private Image portrait;
    private int frame = 0;

    private final Font nameFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Pixel.getValue()),30);
    private final Font textFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Pixel.getValue()),30);

    public DrawDialogues(GraphicsContext g) {
        super(g);
    }

    @SuppressWarnings("unchecked")
    public boolean setDialogues(ArrayList<String> dia, String speaker, Image portrait){
        dialogues = (ArrayList<String>) dia.clone();
        this.speaker = speaker;
        this.portrait = portrait;

        return startDialogue;
    }

    private static Image portraitOf(String who) {
        return switch (who) {
            case "MARA" -> CoordinateToDraw.Coordinate.setupPNG("Player/down");
            case "BOSS" -> CoordinateToDraw.Coordinate.setupPNG("Monsters/CarrierBoss");
            case "TABBY" -> CoordinateToDraw.Coordinate.setupPNG("Monsters/Kitten0");
            case "SNOWY" -> CoordinateToDraw.Coordinate.setupPNG("Monsters/Kitten1");
            case "SHADOW" -> CoordinateToDraw.Coordinate.setupPNG("Monsters/Kitten2");
            default -> null;
        };
    }

    public void draw(){
        String line0 = dialogues.getFirst();
        String speaker = this.speaker;
        Image portrait = this.portrait;
        int sep = line0.indexOf("::");
        if (sep > 0) {
            speaker = line0.substring(0, sep);
            portrait = portraitOf(speaker);
            line0 = line0.substring(sep + 2);
        }
        panel(X, Y, W, H);

        int px = X + 24, py = Y + (H - PORTRAIT)/2;
        g.setFill(Color.rgb(52, 48, 76));
        g.fillRoundRect(px, py, PORTRAIT, PORTRAIT, 12, 12);
        if (portrait != null)
            g.drawImage(portrait, px + 8, py + 8, PORTRAIT - 16, PORTRAIT - 16);

        if (!speaker.isEmpty()) {
            int nameW = (int) textWidth(speaker, nameFont) + 40;
            panel(X + 24, Y - 24, nameW, 40);
            g.setFont(nameFont);
            g.setFill(DrawInventory.ACCENT);
            g.fillText(speaker, X + 44, Y + 4);
        }

        g.setFont(textFont);
        g.setFill(DrawInventory.TEXT);
        int y = Y + 56;

        double maxWidth = W - (PORTRAIT + 28) - 48 - 24;
        for (String paragraph : line0.split("/n|\n")) {
            for (String line : wrap(paragraph, maxWidth)) {
                g.fillText(line, px + PORTRAIT + 28, y);
                y += 30;
            }
        }

        if ((frame++ / 30) % 2 == 0) {
            g.setFill(DrawInventory.MUTED);
            String hint = dialogues.size() > 1 ? "E - next" : "E - close";
            g.fillText(hint, X + W - 24 - textWidth(hint, textFont), Y + H - 18);
        }
    }

    private java.util.List<String> wrap(String text, double maxWidth) {
        java.util.List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = cur.isEmpty() ? word : cur + " " + word;
            if (!cur.isEmpty() && textWidth(test, textFont) > maxWidth) {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            } else
                cur = new StringBuilder(test);
        }
        lines.add(cur.toString());
        return lines;
    }

    private void panel(int x, int y, int w, int h) {
        g.setFill(DrawInventory.PANEL);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setStroke(DrawInventory.ACCENT);
        g.setLineWidth(3);
        g.strokeRoundRect(x + 1.5, y + 1.5, w - 3, h - 3, 18, 18);
    }

    public boolean nextDialog(){
        dialogues.removeFirst();
        if(dialogues.isEmpty()){
            startDialogue = false;
            return false;
        }
        return true;
    }

    public void startDialogue(){
        if (dialogues != null && !dialogues.isEmpty())
            startDialogue = true;
    }
    public void clear(){
        dialogues = null;
    }
}
