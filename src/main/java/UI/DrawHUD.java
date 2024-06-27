package UI;

import CoordinateToDraw.Objects.assets.Pickable.HeartObject;
import CoordinateToDraw.Objects.assets.Pickable.ManaObject;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import org.example.gra.GameScene;

public class DrawHUD extends Draw{
    private GameScene scene;

    public DrawHUD(GameScene scene, GraphicsContext g) {
        super(g);
        this.scene = scene;
    }

    public void draw(){
        int fullHealth = scene.getPlayer().getHealth()/2;
        int halfHealth = scene.getPlayer().getHealth()%2;
        int mana = scene.getPlayer().getMana();
        int X = Resolutions.TileSize.getValue()/2, Y = Resolutions.TileSize.getValue()/2;
        int Size = Resolutions.TileSize.getValue()/2;

        HeartObject HP = new HeartObject(0,0,scene);

        for(int i = 0 ; i< fullHealth; i++){
            g.drawImage(HP.getFullHP(), X, Y, Size, Size);
            X += Size + 2;
        }
        if(halfHealth != 0)
            g.drawImage(HP.getHalfHP(), X, Y, Size, Size);

        ManaObject M = new ManaObject(0,0,scene);
        X = Resolutions.TileSize.getValue()/2;
        Y += Resolutions.TileSize.getValue()/2;

        for(int i = 0 ; i< mana; i++){
            g.drawImage(M.getImage(), X, Y, Size, Size);
            X += Size - 8;
        }
    }

    @Override
    public void drawWindow(int x, int y, int w, int h) {

    }
}
