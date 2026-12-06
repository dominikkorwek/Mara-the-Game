package org.example.gra;

import CoordinateToDraw.Coordinate;
import UI.Style;
import enums.Resolutions;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class EndScene extends Scene {
    private final GraphicsContext g;
    private final Canvas canvas;
    private final Image background = Coordinate.setupPNG("Other/title");
    private final Image kittens[] = {Coordinate.setupPNG("Monsters/Kitten0"), Coordinate.setupPNG("Monsters/Kitten1"),
            Coordinate.setupPNG("Monsters/Kitten2"), Coordinate.setupPNG("Player/down")};
    private final long start = System.nanoTime();
    private AnimationTimer loop;

    public EndScene(StackPane parent, double height, double width, SceneHandler handler) {
        super(parent, width * Resolutions.WindowScale, height * Resolutions.WindowScale, Color.BLACK);
        canvas = new Canvas(width, height);
        g = canvas.getGraphicsContext2D();
        g.setImageSmoothing(false);
        canvas.setScaleX(Resolutions.WindowScale);
        canvas.setScaleY(Resolutions.WindowScale);
        parent.getChildren().add(canvas);

        setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case ENTER, E, SPACE, ESCAPE -> {
                    loop.stop();
                    handler.changeToMainMenu();
                }
            }
        });
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                paint();
            }
        };
        loop.start();
        canvas.setFocusTraversable(true);
        canvas.requestFocus();
    }

    private void paint() {
        double t = (System.nanoTime() - start) / 1e9;
        double w = canvas.getWidth(), h = canvas.getHeight(), cx = w / 2;
        g.setTextAlign(TextAlignment.LEFT);
        g.drawImage(background, 0, 0, w, h);
        Style.dim(g, Color.rgb(6, 4, 16, 0.55));

        double fade = Math.min(1, t / 1.5);
        g.setGlobalAlpha(fade);
        Style.centered(g, "THE END", Style.TITLE_HUGE, Style.ACCENT, cx, 190);
        Style.centered(g, "ALL THE KITTENS ARE SAFE", Style.BUTTON, Color.rgb(244, 240, 228), cx, 242);

        for (int i = 0; i < kittens.length; i++) {
            double bob = Math.round(Math.sin(t * 2 + i) * 3);
            g.drawImage(kittens[i], cx - 4 * 66 / 2.0 + i * 66 + 3, 300 + bob, 60, 60);
        }
        Style.centered(g, "THANK YOU FOR PLAYING", Style.BUTTON, Style.ACCENT, cx, 420);
        if ((int) (t * 1.5) % 2 == 0)
            Style.centered(g, "ENTER  MAIN MENU", Style.HINT, Color.rgb(244, 240, 228, 0.7), cx, h - 30);
        g.setGlobalAlpha(1.0);
    }
}
