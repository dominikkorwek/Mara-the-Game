package CoordinateToDraw.Objects.assets.Pickable;

import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Objects.DefaultObject;
import enums.MusicPaths;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public abstract class PickableObject extends DefaultObject {
    protected final String name, textToShow;
    public PickableObject(double TileX, double TileY, GameScene scene, String name, String textToShow, Image img) {
        super(TileX, TileY,scene,img,new Rectangle(0,0,res/2.0,res/2.0));
        this.name = name;
        this.textToShow = textToShow;
    }

    @Override
    public void handleObjectInteraction(Entity entity) {
        if (entity instanceof Player){
            scene.playSound(MusicPaths.PICKUPITEMS.getPath());
            ((Player) entity).getInventory().add(this);
            scene.delete(this);
        }
    }

    public void uponUse(){
        scene.getPlayer().getInventory().remove(this);
    }
    public String getName() {
        return name;
    }
    public String getTextToShow() {
        return textToShow;
    }
}
