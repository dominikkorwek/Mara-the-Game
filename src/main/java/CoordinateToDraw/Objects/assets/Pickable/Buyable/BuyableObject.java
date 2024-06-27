package CoordinateToDraw.Objects.assets.Pickable.Buyable;

import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import javafx.scene.image.Image;
import org.example.gra.GameScene;

public class BuyableObject extends PickableObject {
    private final int money;

    public BuyableObject(int worldx, int worldy, GameScene scene, String name, String textToShow, Image img, int money) {
        super(worldx, worldy, scene, name, textToShow, img);
        this.money = money;
    }

    public void buy(InventoryHandling seller, Player buyer){
        if (buyer.getCoins() < money){
            //todo muzyka ze nie mozna
            return;
        }

        seller.getInventory().remove(this);
        buyer.getInventory().add(this);
        buyer.addCoin(-money);
    }

    public int getMoney() {
        return money;
    }
}
