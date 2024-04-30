package org.example.gra;

import enums.FontEnum;
import enums.Resolutions;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.Objects;

public class TitleScene extends Scene{
    private final GraphicsContext gc;
    private final Canvas canvas;
    private final Font titleFont;
    private final Font font;
    private final Main main;


    public TitleScene(StackPane parent, double height, double width, Main main){
        super(parent,width,height, Color.web("67A600FF"));

        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();
        parent.getChildren().add(canvas);

        titleFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),80);
        font = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),40);
        Cursor cursor = new ImageCursor(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Other/cursor_smile.PNG"))));
        setCursor(cursor);
        this.main = main;
    }

    public void startTitle(){
        paintComponent(gc);
    }



    public void paintComponent(GraphicsContext g) {
        double X = canvas.getWidth() / 2;
        double Y = Resolutions.TileSize.getValue();


        canvas.setOnMouseMoved(event -> {
            g.fillText("START", X, Y * 4);
            g.fillText("LOAD", X, Y * 5);
            g.fillText("EXIT", X, Y * 6);


            g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

            g.setFont(font);

            double x = event.getX();
            double y = event.getY();

            if (x > X -60 && x < X + 60 && y > Y * 4 - 30 && y < Y * 4) {
                g.fillText("> START", X, Y * 4);
            }
            else {
                g.fillText("START", X, Y * 4);
            }
            if (x > X - 60 && x < X + 60 && y > Y * 5 - 30 && y < Y * 5) {
                g.fillText("> LOAD", X, Y * 5);
            }else {
                g.fillText("LOAD", X, Y * 5);
            }
            if (x > X - 60 && x < X + 60 && y > Y * 6 - 30 && y < Y * 6) {
                g.fillText("> EXIT", X, Y * 6);
            }else{
                g.fillText("EXIT", X, Y * 6);
            }

            g.setFont(titleFont);
            g.setTextAlign(TextAlignment.CENTER);

            g.setFill(Color.rgb(35, 35, 35));
            g.fillText("MARA THE GAME", X + 5, Y * 2);

            g.setFill(Color.WHITE);
            g.fillText("MARA THE GAME", X, Y * 2);
        });

        canvas.setOnMouseClicked(event -> {
            double x = event.getX();
            double y = event.getY();

            if (x > X -60 && x < X + 60 && y > Y * 4 - 30 && y < Y * 4) {
                main.changeToPlay();
            }
            if (x > X - 60 && x < X + 60 && y > Y * 5 - 30 && y < Y * 5) {

            }
            if (x > X - 60 && x < X + 60 && y > Y * 6 - 30 && y < Y * 6) {
                main.stage.close();
            }
        });
    }
}
