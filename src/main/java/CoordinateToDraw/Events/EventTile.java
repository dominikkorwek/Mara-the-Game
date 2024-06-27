package CoordinateToDraw.Events;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import enums.GameStates;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public abstract class EventTile extends Coordinate {
    private final Image afteruse;
    private Image actImage;
    public boolean used = false;
    public boolean latelyHit = false;


    public EventTile(int TileX, int TileY, GameScene scene,String path1, String path2) {
        super(TileX*res, TileY*res,scene, new Rectangle(res/3.0, res*2/3.0,res/3.0,res/6.0));

        actImage = setupPNG(STR."Tiles/\{path1}");
        afteruse = setupPNG(STR."Tiles/\{path2}");
    }


    public void draw(GraphicsContext g){
        int ScreenX = worldX - scene.getScreenX();
        int ScreenY = worldY - scene.getScreenY();

        if (worldX >= scene.getScreenX() - res &&
                worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY >= scene.getScreenY() - res&&
                worldY <= scene.getScreenY() + Resolutions.Height.getValue())
            g.drawImage(actImage,ScreenX,ScreenY,res, res);
    }

    public void hit(Monster entity){
        actImage = afteruse;
        scene.gameState = GameStates.DIALOGUESTATE;
    }

}
