package StatusEffect;

import CoordinateToDraw.Entities.Entity;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Objects;

public abstract class DefaultEffect  {
    protected int timeToEnd;
    protected Image imageStatus;
    protected Entity possesingBy;



    public DefaultEffect(Entity entity, int timeToEnd) {
        this.possesingBy = entity;
        this.timeToEnd = timeToEnd;
    }
    public boolean update(){
        timeToEnd--;

        return timeToEnd == 0;
    }
    public void draw(GraphicsContext g,int ScreenX,int ScreenY) {
        g.drawImage(imageStatus,ScreenX,ScreenY,Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue());
    }
    public Image setupGIF(String path){
        return new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/StatusEffects/" + path + ".gif")));
    }

    @Override
    public boolean equals(Object o){
        return getClass() == o.getClass();
    }
}
