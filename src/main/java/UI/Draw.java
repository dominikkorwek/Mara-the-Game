package UI;

import enums.FontEnum;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public abstract class Draw {
    protected final GraphicsContext g;
    protected final int res = Resolutions.TileSize.getValue();
    protected final int halfScreenX = Resolutions.Width.getValue()/2;
    protected final Font font = Font.loadFont(getClass().getResourceAsStream(FontEnum.Pixel.getValue()),22);
    protected final Font TitleFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Pixel.getValue()),46);

    public Draw(GraphicsContext g) {
        this.g = g;
    }

    public abstract void draw();

     protected void drawWindow(int x, int y, int w, int h){
         g.setFill(Color.rgb(0,0,0,0.7));
         g.fillRoundRect(x,y,w,h,25,25);
         g.setStroke(Color.WHITE);
         g.setLineWidth(5);
         g.strokeRoundRect(x+5,y +5, w- 10, h - 10,35,35);
     }

     protected void drawText(String text, Font font,int y){
         g.setFont(font);
         double x = halfScreenX - textWidth(text, font)/2;

         g.fillText(text, x, y);
     }

     protected static double textWidth(String text, Font font){
         Text t = new Text(text);
         t.setFont(font);
         return t.getBoundsInLocal().getWidth();
     }
}
