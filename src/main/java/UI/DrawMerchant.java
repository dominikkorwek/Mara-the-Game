package UI;

import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import CoordinateToDraw.Objects.assets.Pickable.CoinObject;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.gra.GameScene;

public class DrawMerchant extends DrawInventory implements ClearData{
    private static final int MESSAGE_TIME = 120;

    private final GameScene scene;
    private final PickableObject coin;

    private String message;
    private Color messageColor = Color.WHITE;
    private int messageTimer = 0;

    public DrawMerchant(GraphicsContext g, GameScene scene) {
        super(g, "SHOP", 48, 48, 3, 64,
                48, 372, 288, 168);
        this.scene = scene;
        coin = new CoinObject(-1,-1,scene);
    }

    @Override
    public void draw() {
        super.draw();
        drawPrices();
        drawMessage();
    }

    @Override
    public void update(int[] arr) {
        super.update(arr);
        if (messageTimer > 0)
            messageTimer--;
    }

    @Override
    public void use() {
        if (selectedIndex() >= inv.size()) {
            showMessage("SOLD OUT!", Color.ORANGE);
            return;
        }

        BuyableObject o = (BuyableObject) inv.get(selectedIndex());
        int missing = o.getMoney() - scene.getPlayer().getCoins();

        if (o.buy(entity, scene.getPlayer()))
            showMessage(STR."BOUGHT: \{o.getName().toUpperCase()}", Color.LIGHTGREEN);
        else
            showMessage(STR."NOT ENOUGH COINS! (NEED \{missing} MORE)", Color.rgb(255, 90, 90));
    }

    private void showMessage(String text, Color color) {
        message = text;
        messageColor = color;
        messageTimer = MESSAGE_TIME;
    }

    private void drawMessage() {
        if (messageTimer <= 0)
            return;

        int w = res*8;
        int h = (int) (res*1.2);
        int x = halfScreenX - w/2 + res*2;
        int y = res;
        drawPanel(x, y, w, h, null);

        double alpha = Math.min(1.0, messageTimer / 30.0);
        g.setFill(Color.color(messageColor.getRed(), messageColor.getGreen(), messageColor.getBlue(), alpha));
        g.setFont(bodyFont);
        g.fillText(message, x + (w - textWidth(message, bodyFont))/2, y + h/2.0 + res/8.0);
    }

    @Override
    protected String hint() {
        return "E - buy     ESC - close";
    }

    private void drawPrices(){
        int y = panelBottom() - 24;
        int left = panelX() + PADDING;

        if (selectedIndex() < inv.size())
            drawMoney("PRICE", ((BuyableObject) inv.get(selectedIndex())).getMoney(), left, y);
        drawMoney("YOU", scene.getPlayer().getCoins(), left + panelW()/2, y);
    }

    private void drawMoney(String label, int value, int x, int y){
        g.setFont(bodyFont);
        g.setFill(MUTED);
        g.fillText(label, x, y);
        double after = x + textWidth(label, bodyFont) + 4;
        g.drawImage(coin.getImage(), after, y - 20, 32, 32);
        g.setFill(TEXT);
        g.fillText(String.valueOf(value), after + 32, y);
    }

    public void clear(){
        entity = null;
        messageTimer = 0;
    }

    public boolean isableToLoad(){
        return entity != null;
    }
}
