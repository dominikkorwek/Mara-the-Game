package Map.Tiles;

import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Tiles {
    private final boolean colision;
    Image tileImage;

    public Tiles(boolean colision, Image tileImage) {
        this.colision = colision;
        this.tileImage = tileImage;
    }

    public void draw(GraphicsContext g, double x, double y){
        g.drawImage(tileImage,x,y);
    }

    public boolean Colision(){
        return colision;
    }


}
