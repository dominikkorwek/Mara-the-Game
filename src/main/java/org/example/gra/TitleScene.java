package org.example.gra;

import enums.FontEnum;
import enums.Resolutions;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

@SuppressWarnings({"preview", "BusyWait"})
public class TitleScene extends Scene implements Runnable{
    private final GraphicsContext g;
    private final Canvas canvas;
    private final Font titleFont;
    private final Font font;
    private final SceneHandler sceneHandler;
    private final String[] text = {"START", "LOAD","EXIT"};
    private int option = 0;


    public TitleScene(StackPane parent, double height, double width, SceneHandler sceneHandler){
        super(parent,width,height,Color.BLUE);

        canvas = new Canvas(width, height);
        g = canvas.getGraphicsContext2D();
        parent.getChildren().add(canvas);

        titleFont = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),80);
        font = Font.loadFont(getClass().getResourceAsStream(FontEnum.Algerian.getValue()),40);
        this.sceneHandler = sceneHandler;

        setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case W -> option = (option - 1 + text.length) % text.length;
                case S -> option = (option + 1) % text.length;
                case ENTER -> handle();
            }
        });

        canvas.setFocusTraversable(true);
        canvas.requestFocus();
    }

    public void startTitle(){
        Thread gamethread = new Thread(this);
        gamethread.start();
    }

    @Override
    public void run() {
        while (sceneHandler.stage.getScene() == this) {
            Platform.runLater(this::paintComponent);
            try {
                Thread.sleep(16); // Ogranicza pętlę do około 60 FPS
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void paintComponent() {
        int X = (int) (canvas.getWidth() / 2);
        int Y = Resolutions.TileSize.getValue();

        g.setTextAlign(TextAlignment.CENTER);


        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setFont(font);
        g.setFill(Color.WHITE);

        for (int i = 0 ; i < text.length;i++)
            if (option == i) g.fillText(STR."> \{text[i]} <",X,Y*(4 + i));
            else g.fillText(text[i],X,Y*(4 + i));

        g.setFont(titleFont);
        g.setFill(Color.rgb(35, 35, 35));
        g.fillText("MARA THE GAME",X*1.02,Y*2.1);

        g.setFill(Color.WHITE);
        g.fillText("MARA THE GAME", X, Y * 2);
    }

    private void handle(){
        switch (option){
            case 0 -> sceneHandler.changeToPlay();
            case 2 -> sceneHandler.stage.close();
        }
    }

}