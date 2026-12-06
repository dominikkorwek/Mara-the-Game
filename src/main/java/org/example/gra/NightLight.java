package org.example.gra;

import enums.DirectionEnum;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

public class NightLight {
    private static final int SCALE = 6;
    private static final double NIGHT_ALPHA = 0.84;
    private static final int NIGHT_R = 6, NIGHT_G = 10, NIGHT_B = 30;

    private static final double CLEAR_RADIUS = 90, FADE_RADIUS = 250;
    private static final double BASE_R = 80;
    private static final double FAR_HALF = 220;
    private static final double LENGTH = 420;
    private static final double SOFT = 60;

    private final int w, h;
    private final WritableImage mask;
    private final int[] pixels;

    public NightLight(int screenW, int screenH) {
        w = screenW / SCALE;
        h = screenH / SCALE;
        mask = new WritableImage(w, h);
        pixels = new int[w * h];
    }

    private static double smooth(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    static double coneLight(double u, double v) {
        double dist;
        if (u < 0)
            dist = Math.hypot(u, v) - BASE_R;
        else if (u <= LENGTH) {
            double half = BASE_R + (FAR_HALF - BASE_R) * (u / LENGTH);
            double slope = Math.hypot(1, (FAR_HALF - BASE_R) / LENGTH);
            dist = (Math.abs(v) - half) / slope;
        } else
            dist = Math.hypot(u - LENGTH, Math.max(0, Math.abs(v) - FAR_HALF));
        double light = 1 - smooth((dist + SOFT * 0.5) / SOFT);
        if (u > 0)
            light *= 1 - smooth((u - LENGTH * 0.6) / (LENGTH * 0.4));
        return light;
    }

    public void draw(GraphicsContext gc, double cx, double cy, DirectionEnum dir, boolean laser, boolean dungeon,
                     java.util.List<double[]> glows) {
        double clear = dungeon ? 40 : CLEAR_RADIUS, fade = dungeon ? 105 : FADE_RADIUS;
        double nightAlpha = dungeon ? 0.97 : NIGHT_ALPHA;
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                double dx = (i + 0.5) * SCALE - cx, dy = (j + 0.5) * SCALE - cy;
                double light = 1 - smooth((Math.hypot(dx, dy) - clear) / (fade - clear));
                if (laser) {
                    double u, v;
                    switch (dir) {
                        case UP -> { u = -dy; v = dx; }
                        case DOWN -> { u = dy; v = dx; }
                        case LEFT -> { u = -dx; v = dy; }
                        default -> { u = dx; v = dy; }
                    }
                    light = Math.max(light, coneLight(u, v));
                }
                for (double[] g : glows)
                    light = Math.max(light, 0.85 * (1 - smooth((Math.hypot((i + 0.5) * SCALE - g[0], (j + 0.5) * SCALE - g[1]) - 20) / 55)));
                int a = (int) Math.round(255 * nightAlpha * (1 - light));
                pixels[j * w + i] = (a << 24) | (NIGHT_R << 16) | (NIGHT_G << 8) | NIGHT_B;
            }
        }
        PixelWriter pw = mask.getPixelWriter();
        pw.setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);

        boolean smoothing = gc.isImageSmoothing();
        gc.setImageSmoothing(true);
        gc.drawImage(mask, 0, 0, w * SCALE, h * SCALE);
        gc.setImageSmoothing(smoothing);
    }
}
