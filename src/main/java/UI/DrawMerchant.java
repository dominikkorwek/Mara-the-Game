package UI;

import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import CoordinateToDraw.Objects.assets.Pickable.CoinObject;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import enums.FontEnum;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.example.gra.GameScene;

public class DrawMerchant extends DrawInventory implements ClearData{
    private final GameScene scene;
    private final PickableObject coin;
    private final Font font = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),20);

    public DrawMerchant(GraphicsContext g, GameScene scene) {
        super(g,1,1,5,7);
        this.scene = scene;
        coin = new CoinObject(-1,-1,scene);
    }

    @Override
    public void draw() {
        super.draw();
        drawCoin();
        drawCost();
    }

    @Override
    public void use() {
        BuyableObject o = (BuyableObject) inv.get(Y * 6 + X);
        o.buy(entity, scene.getPlayer());
    }

    public void drawCoin(){
        int coins = scene.getPlayer().getCoins();
        int X = SceneX + SceneW - res*2;
        int Y = SceneY + SceneH - res/2;
        int W = res*2;
        int H = res;

        drawWindowWithMoney(X,Y,W,H, String.valueOf(coins));
    }

    public void drawCost(){
        int cost = ((BuyableObject) inv.get(Y * 6 + X)).getMoney();
        int X = SceneX;
        int Y = SceneY + SceneH - res/2;
        int W = res*2;
        int H = res;

        drawWindowWithMoney(X,Y,W,H, String.valueOf(cost));
    }

    public void drawWindowWithMoney(int X, int Y,int W, int H, String value){
        drawWindow(X,Y,W,H);
        g.setFill(Color.WHITE);
        g.setFont(font);

        Y += res/4;
        X+= (int) (res/2.5);
        g.drawImage(coin.getImage(),X,Y,res/2.0,res/2.0);
        X += (int) (res*0.5);
        Y += (int) (res/2.5);
        g.fillText(String.valueOf(value),X,Y);
    }


    public void clear(){
        entity = null;
    }

    public boolean isableToLoad(){
        return entity != null;
    }
}