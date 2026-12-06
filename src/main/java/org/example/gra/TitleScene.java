package org.example.gra;

import CoordinateToDraw.Coordinate;
import UI.Style;
import enums.Resolutions;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

@SuppressWarnings({"BusyWait"})
public class TitleScene extends Scene implements Runnable{
    private static final int FIREFLIES = 16;

    private final GraphicsContext g;
    private final Canvas canvas;
    private final SceneHandler sceneHandler;
    private final String[] text = {"START", "LOAD","EXIT"};
    private final Image background = Coordinate.setupPNG("Other/title");
    private final Image paw = Coordinate.setupPNG("Weapons/PawInv");
    private final long startTime = System.nanoTime();
    private int option = 0;
    private int messageFrames = 0;

    public TitleScene(StackPane parent, double height, double width, SceneHandler sceneHandler){
        super(parent,width*Resolutions.WindowScale,height*Resolutions.WindowScale,Color.BLACK);

        canvas = new Canvas(width, height);
        g = canvas.getGraphicsContext2D();
        g.setImageSmoothing(false);
        canvas.setScaleX(Resolutions.WindowScale);
        canvas.setScaleY(Resolutions.WindowScale);
        parent.getChildren().add(canvas);

        this.sceneHandler = sceneHandler;

        setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case W, UP -> option = (option - 1 + text.length) % text.length;
                case S, DOWN -> option = (option + 1) % text.length;
                case ENTER, E, SPACE -> handle();
            }
        });

        canvas.setFocusTraversable(true);
        canvas.requestFocus();
    }

    public void startTitle(){
        Thread gamethread = new Thread(this);
        gamethread.setDaemon(true);
        gamethread.start();
    }

    @Override
    public void run() {
        while (sceneHandler.stage.getScene() == this) {
            Platform.runLater(this::paintComponent);
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void paintComponent() {
        double t = (System.nanoTime() - startTime) / 1e9;
        double w = canvas.getWidth(), h = canvas.getHeight();
        double cx = w / 2;

        g.setTextAlign(TextAlignment.LEFT);
        g.drawImage(background, 0, 0, w, h);
        drawFireflies(t);
        drawTitle(cx, t);
        drawMenu(cx);

        if (messageFrames > 0) {
            messageFrames--;
            Style.centered(g, "NO SAVE FOUND", Style.HINT, Style.ACCENT, cx, h - 22);
        } else
            Style.centered(g, "W / S  MOVE      ENTER  SELECT", Style.HINT, Color.rgb(244, 240, 228, 0.7), cx, h - 22);
    }

    private void drawFireflies(double t) {
        for (int i = 0; i < FIREFLIES; i++) {
            double phase = i * 2.399;
            double x = 40 + (i * 61 % 880) + 22 * Math.sin(t * 0.45 + phase);
            double y = 360 + (i * 37 % 170) + 14 * Math.sin(t * 0.6 + phase * 1.7);
            double glow = 0.5 + 0.5 * Math.sin(t * 1.6 + phase * 3);
            int px = (int) x / 3 * 3, py = (int) y / 3 * 3;
            g.setFill(Color.rgb(255, 236, 130, 0.05 + 0.05 * glow));
            g.fillOval(px - 10, py - 10, 23, 23);
            g.setFill(Color.rgb(255, 236, 130, 0.10 + 0.10 * glow));
            g.fillOval(px - 5, py - 5, 13, 13);
            g.setFill(Color.rgb(255, 244, 170, 0.45 + 0.55 * glow));
            g.fillRect(px, py, 3, 3);
        }
    }

    private void drawTitle(double cx, double t) {
        String title = "MARA THE GAME";
        double bob = Math.round(Math.sin(t * 1.4) * 3);
        double y = 150 + bob;
        g.setFont(Style.TITLE_HUGE);

        g.setFill(Color.rgb(20, 12, 40, 0.9));
        for (int dx = -4; dx <= 4; dx += 4)
            for (int dy = -4; dy <= 8; dy += 4)
                Style.centered(g, title, Style.TITLE_HUGE, Color.rgb(20, 12, 40), cx + dx, y + dy);
        Style.centered(g, title, Style.TITLE_HUGE, Style.ACCENT, cx, y);

        Style.centered(g, "A TINY CAT ADVENTURE", Style.BUTTON, Color.rgb(244, 240, 228, 0.9), cx, y + 46);
    }

    private void drawMenu(double cx) {
        int bw = 300, bh = 58, x = (int) cx - bw / 2 + 60, y = 290;
        for (int i = 0; i < text.length; i++) {
            Style.button(g, x, y, bw, bh, text[i], option == i);
            if (option == i)
                g.drawImage(paw, x - 54, y + 5, 48, 48);
            y += bh + 14;
        }
    }

    private void handle(){
        switch (option){
            case 0 -> sceneHandler.changeToPlay();
            case 1 -> {
                if (Save.SaveManager.exists()) sceneHandler.changeToPlay(true);
                else messageFrames = 120;
            }
            case 2 -> sceneHandler.stage.close();
        }
    }
}
