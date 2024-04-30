package CoordinateToDraw.Objects;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Entity;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.Objects;

public abstract class DefaultObject extends Coordinate {
    protected String name;
    protected Boolean collision;
    protected Image image;
    private final Rectangle objectColision = new Rectangle(0,0,
            Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue());

    public DefaultObject(int TileX, int TileY,GameScene scene) {
        super(TileX,TileY,scene);
    }


    public void draw(GraphicsContext g){
        int ScreenX = worldX - scene.getScreenX();
        int ScreenY = worldY - scene.getScreenY();

        if (worldX >= scene.getScreenX() - Resolutions.TileSize.getValue() &&
                worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY>= scene.getScreenY() - Resolutions.TileSize.getValue()&&
                worldY <= scene.getScreenY() + Resolutions.Height.getValue())
            g.drawImage(image,ScreenX,ScreenY,Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue());
    }

    public Image setupPNG(String path){
        return new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/objects/" + path + ".png")));
    }



    public abstract void handleObjectInteraction(Entity entity);

    //          getters
    public Rectangle getObjectColision() {return objectColision;}
    public Image getImage() {
        return image;
    }
    public Boolean getCollision() {return collision;}
}
