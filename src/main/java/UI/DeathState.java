package UI;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.gra.SceneHandler;

@SuppressWarnings("preview")
public class DeathState extends Draw implements PickOption{


    private int option = 0;
    private final String[] text = {"RETRY","EXIT"};

    public DeathState(GraphicsContext g) {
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
        drawText("GAME OVER!", TitleFont,y);
        y+= res*4;

        for (int i = 0 ;i < text.length;i ++){
            if (option == i) drawText(STR."> \{text[i]} <", font,y);
            else drawText(text[i], font,y);
            y+= res;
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
