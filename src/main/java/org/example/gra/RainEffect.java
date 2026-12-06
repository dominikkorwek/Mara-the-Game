package org.example.gra;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Random;

public class RainEffect {
    private static final int DROPS = 170, SPLASHES = 22;
    private static final double WIND = 0.28;

    private final int w, h;
    private final double[] x = new double[DROPS], y = new double[DROPS], speed = new double[DROPS], len = new double[DROPS];
    private final double[] sx = new double[SPLASHES], sy = new double[SPLASHES];
    private final int[] sAge = new int[SPLASHES];
    private final Random rnd = new Random(7);

    public RainEffect(int w, int h) {
        this.w = w;
        this.h = h;
        for (int i = 0; i < DROPS; i++) {
            x[i] = rnd.nextDouble() * (w + 120) - 60;
            y[i] = rnd.nextDouble() * h;
            speed[i] = 14 + rnd.nextDouble() * 12;
            len[i] = 9 + speed[i] * 0.45;
        }
        for (int i = 0; i < SPLASHES; i++) {
            sAge[i] = rnd.nextInt(10);
            respawnSplash(i);
        }
    }

    private void respawnSplash(int i) {
        sx[i] = rnd.nextDouble() * w;
        sy[i] = rnd.nextDouble() * h;
        sAge[i] = 0;
    }

    public void drawFrame(GraphicsContext g) {
        g.setFill(Color.rgb(24, 40, 70, 0.10));
        g.fillRect(0, 0, w, h);

        g.setLineWidth(1.6);
        for (int i = 0; i < DROPS; i++) {
            double shade = (speed[i] - 14) / 12.0;
            g.setStroke(Color.rgb(190, 215, 255, 0.28 + 0.30 * shade));
            g.strokeLine(x[i], y[i], x[i] + len[i] * WIND, y[i] + len[i]);
            y[i] += speed[i];
            x[i] += speed[i] * WIND;
            if (y[i] > h) {
                y[i] = -len[i];
                x[i] = rnd.nextDouble() * (w + 120) - 60;
            }
        }

        for (int i = 0; i < SPLASHES; i++) {
            double a = 1 - sAge[i] / 9.0;
            g.setStroke(Color.rgb(200, 225, 255, 0.45 * a));
            g.setLineWidth(1.2);
            double r = 2 + sAge[i] * 0.9;
            g.strokeOval(sx[i] - r, sy[i] - r * 0.45, 2 * r, r * 0.9);
            if (++sAge[i] > 9) respawnSplash(i);
        }
    }
}
