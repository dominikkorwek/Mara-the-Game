package UI;


import CoordinateToDraw.Objects.assets.Pickable.HeartObject;
import enums.FontEnum;
import enums.GameStates;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.example.gra.GameScene;

public class UI {
    private final GameScene scene;
    private GraphicsContext g;
    private final Font font;
    private String dialogue;

    public UI(GameScene scene) {
        this.scene = scene;
        font = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),20);
    }

    public void draw(GraphicsContext g){
        this.g = g;

        g.setFont(font);
        g.setFill(Color.WHITE);

        if(scene.gameState == GameStates.DIALOGUESTATE){
            drawDialogueScreen();
        }

        if(scene.gameState == GameStates.PLAYSTATE){
            drawHUD();
        }
        if(scene.gameState == GameStates.PAUSESTATE){
            drawPauseScreen();
        }
    }

    private void drawDialogueScreen(){
        int x = Resolutions.TileSize.getValue();
        int y = Resolutions.TileSize.getValue()/2 ;
        int height = Resolutions.TileSize.getValue() * 3 ;
        int width = Resolutions.Width.getValue() - x - x;

        drawWindow(x,y,width,height);

        x += Resolutions.TileSize.getValue();
        y += Resolutions.TileSize.getValue();

        g.setFill(Color.WHITE);
        g.setFont(font);
        for (String line : dialogue.split("/n")) {
            g.fillText(line, x, y);
            y += Resolutions.TileSize.getValue()/2;
        }
    }

    private void drawWindow(int x,int y, int width, int height){
        g.setFill(Color.rgb(0,0,0,0.7));
        g.fillRoundRect(x,y,width,height,25,25);
        g.setStroke(Color.WHITE);
        g.setLineWidth(5);
        g.strokeRoundRect(x+5,y +5, width- 10, height - 10,35,35);
    }
    private void drawPauseScreen(){
        String text = "paused";

        g.fillText(text,scene.getWidth()/2, scene.getHeight()/2);
    }

    private void drawHUD(){
        int fullHealth = scene.getPlayer().getHealth()/2;
        int halfHealth = scene.getPlayer().getHealth()%2;
        int X = Resolutions.TileSize.getValue()/2, Y = Resolutions.TileSize.getValue()/2;
        int Size = Resolutions.TileSize.getValue()/2;

        HeartObject HP = new HeartObject(0,0,scene);

        for(int i = 0 ; i< fullHealth; i++){
            g.drawImage(HP.getFullHP(), X, Y, Size, Size);
            X += Size + 2;
        }
        if(halfHealth != 0)
            g.drawImage(HP.getHalfHP(), X, Y, Size, Size);
    }

    public void setDialogue(String dialogue) {
        this.dialogue = dialogue;
    }
}
