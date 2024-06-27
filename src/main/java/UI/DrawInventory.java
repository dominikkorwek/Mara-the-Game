package UI;

import CoordinateToDraw.Entities.InventoryHandling;
import CoordinateToDraw.Objects.assets.Pickable.PickableObject;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;

@SuppressWarnings("preview")
public abstract class DrawInventory extends Draw implements PickOption {
    protected final int res = Resolutions.TileSize.getValue();
    private String text;
    protected ArrayList<? extends PickableObject> inv = new ArrayList<>();
    protected InventoryHandling entity;
    protected final int SceneX,SceneY,SceneW,SceneH;
    protected int X = 0, Y = 0;


    public DrawInventory(GraphicsContext g,double x,double y,double w,double h) {
        super(g);
        SceneH = (int) (h*res);
        SceneW = (int) (w*res);
        SceneX = (int) (x*res);
        SceneY = (int) (y*res);
    }

    public void draw() {
        drawInventory();
        drawInfo();
    }

    private void drawInventory() {
        int res = Resolutions.TileSize.getValue();
        int MinX = SceneX;
        int MinY = SceneY;
        int MaxX = SceneW + SceneX;
        int MaxY = SceneY + SceneH;

        drawWindow(MinX, MinY, MaxX - MinX, MaxY - MinY);

        int x = MinX + res / 4, y = MinY + res / 4;
        for (int i = 0 ; i < inv.size(); i++) {
            PickableObject o = inv.get(i);

            if (Y*6 + X == i){
                drawWindow(x,y,res,res);
            }

            g.drawImage(o.getImage(), x, y, res, res);
            x += (int) (res * 1.1);
            if (x >= MaxX - res) {
                y += res;
                x = MinX + res / 4;
            }
        }
    }

    private boolean change = true;
    @Override
    public void update(int[] arr) {
        inv = entity.getInventory();
        int maxX = SceneW/res - 1;
        int maxY = ((inv.size() + maxX - 1) / maxX);
        int XInLastRow =maxX - maxY*maxX + inv.size() - 1;

        if (change) {
            X -= arr[1];
            X = (X + maxX)%maxX;
            if (Y == maxY - 1 && X > XInLastRow)
                X = (arr[1] == 1) ? XInLastRow : 0;

            Y -= arr[0];
            Y = (Y + maxY)%maxY;
            if (Y ==  maxY - 1 && X > XInLastRow)
                Y = arr[0] == 1 ? maxY - 2 : 0;

            change = false;

            PickableObject o = inv.get(Y*6 + X);
            text = STR."<\{o.getName()}>\n\{o.getTextToShow()}";
        }
        if (arr[0] == 0 && arr[1] == 0)
            change = true;
    }

    private void drawInfo() {
        g.setFont(font);
        int x = res;
        int y = res * 8;
        int w = res * 5;
        int h = res * 3;

        drawWindow(x, y, w, h);

        if (text != null) {
            g.setFont(font);
            g.setFill(Color.WHITE);
            g.fillText(text, x + (double) res / 3, y + res);
        }
    }
    public void setEntity(InventoryHandling entity){
        this.entity = entity;
    }
}