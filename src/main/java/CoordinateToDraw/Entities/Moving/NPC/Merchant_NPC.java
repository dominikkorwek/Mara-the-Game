package CoordinateToDraw.Entities.Moving.NPC;

import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import CoordinateToDraw.Objects.assets.Pickable.KeyObject;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import CoordinateToDraw.Objects.assets.Pickable.SocksObject;
import CoordinateToDraw.Objects.assets.Pickable.TreatObject;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;

public class Merchant_NPC extends NPC implements InventoryHandling {
    private final ArrayList<BuyableObject> inv = new ArrayList<>();
    public Merchant_NPC(GameScene scene, int TileX, int TileY) {
        super(scene, TileX, TileY, new Rectangle(0,res/2.4, res, res-20), 0);
        setInv();
        staying = true;
        Rectangle r = getColisionRectange();
        interactionRectangle = new Rectangle(r.getX(),r.getY(),
                r.getWidth(),r.getHeight() + res*2.2);
    }

    @Override
    protected void setDialogue() {
        dialogues.add("Psst, kitty! Care to trade?\nShiny coins for useful things.");
    }

    @Override
    protected void inArea() {
        scene.setDialogue(dialogues, "MERCHANT", stay_down);
        scene.getUi().setBuying(this);
    }

    private void setInv(){
        inv.add(new KeyObject(-1,-1,scene));
        inv.add(new SocksObject(-1,-1,scene));
        inv.add(new TreatObject(-1,-1,scene));
    }

    @Override
    public void getImages() {
        stay_up = stay_right = stay_left = stay_down = setupGIF("NPC/merchant_down");
    }

    @Override
    public ArrayList<BuyableObject> getInventory() {
        return inv;
    }
}
