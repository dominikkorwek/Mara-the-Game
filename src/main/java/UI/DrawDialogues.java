package UI;

import enums.FontEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;

public class DrawDialogues extends Draw implements ClearData{
    private ArrayList<String> dialogues;
    private boolean startDialogue = false;
    private final Font font = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),20);


    public DrawDialogues(GraphicsContext g) {
        super(g);
    }

    @SuppressWarnings("unchecked")
    public boolean setDialogues(ArrayList<String> dia){
        dialogues = (ArrayList<String>) dia.clone();

        return startDialogue;
    }

    public void draw(){
        int x = Resolutions.TileSize.getValue();
        int y = Resolutions.TileSize.getValue()/2 ;
        int height = Resolutions.TileSize.getValue() * 3 ;
        int width = Resolutions.Width.getValue() - x - x;

        drawWindow(x,y,width,height);

        x += Resolutions.TileSize.getValue();
        y += Resolutions.TileSize.getValue();

        g.setFill(Color.WHITE);
        g.setFont(font);

        String text = dialogues.getFirst();

        for (String line : text.split("/n")) {
            g.fillText(line, x, y);
            y += Resolutions.TileSize.getValue()/2;
        }
    }


    @Override
    public void drawWindow(int x, int y, int w, int h) {

        g.setFill(Color.rgb(0,0,0,0.7));
        g.fillRoundRect(x,y,w,h,25,25);
        g.setStroke(Color.WHITE);
        g.setLineWidth(5);
        g.strokeRoundRect(x+5,y +5, w- 10, h - 10,35,35);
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
