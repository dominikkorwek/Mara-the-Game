package CoordinateToDraw.Entities.InteractiveTile;

import CoordinateToDraw.Weapons.Axe;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

public class TreeTile extends InteractiveTile{
    private boolean used = false;

    public TreeTile( GameScene scene, int TileX, int TileY) {
        super( scene, TileX, TileY,new Rectangle(8,16,res-16,res-20));
        required = new Axe(scene.getPlayer(),scene);
    }

    @Override
    protected void handle() {
        if (used)
            return;

        used = true;
        collisionWithEntities = false;
        actualImage = setupPNG("Tiles/choptree");
        scene.generateParticles(this,Color.rgb(71,31,11));
    }
    @Override
    public void getImages() {
        actualImage = setupPNG("Tiles/drytree");
    }
}
