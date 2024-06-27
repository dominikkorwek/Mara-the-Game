package UI;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class DrawControls extends Draw{
    private String[] text = {"UP: W","DOWN:S", "LEFT:A","RIGHT:D",
    "BACK/PAUSE:ESCAPE","PICK OPTION/NEXT DIALOGUE:E","START DIALOG:F",
            "ATTACK:SPACE"};

    public DrawControls(GraphicsContext g) {
        super(g);

    }

    @Override
    public void draw() {
        int x = halfScreenX - res*3;
        int y = res*2;
        int w = res*6;
        int h = res*8;
        drawWindow(x,y,w,h);
        g.setFill(Color.WHITE);

        y+= res;
        drawText("CONTROLS", TitleFont,y);
        y+= res*2;

        for (int i = 0 ;i < text.length;i ++){
            drawText(text[i], font,y);
            y+= res;
            if (y > h + res){
                y = 5*res;
                x += res*2;
            }
        }
    }
}
