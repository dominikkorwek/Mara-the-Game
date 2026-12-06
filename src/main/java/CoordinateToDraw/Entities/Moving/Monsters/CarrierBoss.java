package CoordinateToDraw.Entities.Moving.Monsters;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.NPC.RescuedCat;
import CoordinateToDraw.Entities.Projectives.Projectives;
import CoordinateToDraw.Objects.assets.Pickable.CoinObject;
import CoordinateToDraw.Objects.assets.Pickable.HeartObject;
import CoordinateToDraw.Weapons.DemonSpear;
import CoordinateToDraw.Weapons.Weapon;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.example.gra.GameScene;

import java.util.ArrayList;
import java.util.List;

public class CarrierBoss extends Monster {
    private enum State { DORMANT, CHASE, WINDUP_SWING, SWING, RECOVER, WINDUP_DASH, DASH, FLEE, HEAL }

    private static final int SIZE = 96;
    private static final int MAX_HP = 24;
    private static final int WALK_SPEED = 3, ENRAGED_SPEED = 4, FLEE_SPEED = 5, DASH_SPEED = 12;
    private static final double SWING_RANGE = 125;
    private static final int HEAL_EVERY = 40;

    private static final double[][] CORNERS = {{17.2, 19.0}, {32.6, 19.0}, {17.2, 31.0}, {32.6, 31.0}};

    private State state = State.DORMANT;
    private int timer, tick, swingFrames, combo;
    private int swingCooldown, dashCooldown;
    private int dashFrames;
    private double dashVx, dashVy;
    private double fleeX, fleeY;
    private int healTimer, blocked, nudge, stuckFrames;
    private int orbit = 1;
    private boolean fled, fled2, enraged, gone;

    public CarrierBoss(GameScene scene, int TileX, int TileY) {
        super(scene, TileX, TileY, new Rectangle(), WALK_SPEED, null, true, 0, MAX_HP);
        colisionRectange = new Rectangle(14, 30, 68, 62);
        weapon = new DemonSpear(this, scene);
        actualImage = stay_down;
    }

    @Override
    public void getImages() {
        up = down = left = right = stay_up = stay_down = stay_left = stay_right = setupPNG("Monsters/CarrierBoss");
    }

    private int cx() { return worldX + 48; }
    private int cy() { return worldY + 61; }

    private double distanceToPlayer() {
        Player p = scene.getPlayer();
        return Math.hypot(centerX(p) - cx(), centerY(p) - cy());
    }

    private void facePlayer() {
        direction = directionFromTo(this, scene.getPlayer());
    }

    private boolean moveToward(int tx, int ty, int spd) {
        int dx = tx - cx(), dy = ty - cy();
        int mx = Integer.signum(dx) * Math.min(spd, Math.abs(dx));
        int my = Integer.signum(dy) * Math.min(spd, Math.abs(dy));
        boolean moved = false;
        if (mx != 0 && tryMove(mx, 0)) moved = true;
        if (my != 0 && tryMove(0, my)) moved = true;

        if (!moved && (mx != 0 || my != 0)) {
            if (++blocked >= 6) { blocked = 0; nudge = 14; }
        } else blocked = 0;
        if (nudge > 0) {
            nudge--;
            if (Math.abs(dx) > Math.abs(dy)) tryMove(0, orbit * spd); else tryMove(orbit * spd, 0);
        }
        return moved;
    }

    private boolean overlapsPlayer() {
        Player p = scene.getPlayer();
        double bx = worldX + colisionRectange.getX(), by = worldY + colisionRectange.getY();
        double px = p.getWorldX() + p.getColisionRectange().getX(), py = p.getWorldY() + p.getColisionRectange().getY();
        return bx < px + p.getColisionRectange().getWidth() && bx + colisionRectange.getWidth() > px
                && by < py + p.getColisionRectange().getHeight() && by + colisionRectange.getHeight() > py;
    }

    public void activate() {
        if (state == State.DORMANT) state = State.CHASE;
    }

    private int walkSpeed() { return enraged ? ENRAGED_SPEED : WALK_SPEED; }

    @Override
    public void update() {
        if (hurtFrames > 0) hurtFrames--;
        if (finale) return;
        if (dying) {
            die();
            return;
        }
        tick++;
        if (swingCooldown > 0) swingCooldown--;
        if (dashCooldown > 0) dashCooldown--;
        if (tick % 120 == 0) orbit = -orbit;

        boolean resting = state == State.FLEE || state == State.HEAL;
        if (!fled && health * 2 <= maxHealth)
            startFlee(false);
        else if (fled && !fled2 && !resting && health * 4 <= maxHealth)
            startFlee(true);

        double dist = distanceToPlayer();
        staying = state != State.CHASE && state != State.FLEE && state != State.DASH;

        switch (state) {
            case DORMANT -> { }
            case CHASE -> chase(dist);
            case WINDUP_SWING -> {
                facePlayer();
                if (--timer <= 0) {
                    state = State.SWING;
                    attacking = true;
                    swingFrames = 0;
                    weapon.reset();
                }
            }
            case SWING -> {
                weapon.update();
                if (++swingFrames > weapon.getDurability() + 2) {
                    attacking = false;
                    weapon.reset();
                    swingCooldown = 25;
                    if (combo > 0) {
                        combo--;
                        state = State.WINDUP_SWING;
                        timer = 10;
                    } else {
                        state = State.RECOVER;
                        timer = enraged ? 16 : 28;
                    }
                }
            }
            case WINDUP_DASH -> {
                facePlayer();
                if (--timer <= 0) {
                    Player p = scene.getPlayer();
                    double dx = centerX(p) - cx(), dy = centerY(p) - cy();
                    double len = Math.max(1, Math.hypot(dx, dy));
                    dashVx = dx / len * DASH_SPEED;
                    dashVy = dy / len * DASH_SPEED;
                    dashFrames = 26;
                    state = State.DASH;
                }
            }
            case DASH -> dash();
            case RECOVER -> {
                if (--timer <= 0) state = State.CHASE;
            }
            case FLEE -> flee();
            case HEAL -> heal();
        }
    }

    private void chase(double dist) {
        facePlayer();

        if (swingCooldown <= 0 && dist < SWING_RANGE) {
            state = State.WINDUP_SWING;
            timer = enraged ? 14 : 22;
            combo = enraged ? 1 : 0;
            return;
        }
        if (dashCooldown <= 0 && dist > 4 * res && dist < 10 * res && random.nextInt(100) < 4) {
            state = State.WINDUP_DASH;
            timer = enraged ? 26 : 36;
            return;
        }

        Player p = scene.getPlayer();
        int tx = centerX(p), ty = centerY(p);
        if (dist < 3.5 * res) {
            double dx = tx - cx(), dy = ty - cy();
            double len = Math.max(1, Math.hypot(dx, dy));
            tx += (int) (-dy / len * 70 * orbit);
            ty += (int) (dx / len * 70 * orbit);
        }
        moveToward(tx, ty, walkSpeed());
    }

    private void dash() {
        boolean moved = tryMove((int) Math.round(dashVx), 0) | tryMove(0, (int) Math.round(dashVy));
        direction = Math.abs(dashVx) > Math.abs(dashVy)
                ? (dashVx < 0 ? enums.DirectionEnum.LEFT : enums.DirectionEnum.RIGHT)
                : (dashVy < 0 ? enums.DirectionEnum.UP : enums.DirectionEnum.DOWN);

        boolean hitPlayer = overlapsPlayer();
        if (hitPlayer)
            scene.getPlayer().hitBy(this, 2);
        if (hitPlayer || !moved || --dashFrames <= 0) {
            state = State.RECOVER;
            timer = hitPlayer ? 30 : 55;
            dashCooldown = enraged ? 150 : 240;
        }
    }

    private void startFlee(boolean second) {
        if (second) fled2 = true; else fled = true;
        attacking = false;
        weapon.reset();
        spawnSlimes(second);

        Player p = scene.getPlayer();
        double best = -1;
        for (double[] c : CORNERS) {
            double d = Math.hypot(c[0] * res - centerX(p), c[1] * res - centerY(p));
            if (d > best) { best = d; fleeX = c[0] * res; fleeY = c[1] * res; }
        }
        state = State.FLEE;
        timer = 150;
        blocked = 0;
        stuckFrames = 0;
    }

    private void spawnSlimes(boolean red) {
        int col = (worldX + 48) / res, row = (worldY + 61) / res;
        int[][] map = scene.getTileManager().getMapNumber();

        ArrayList<int[]> free = new ArrayList<>();
        for (int dr = -5; dr <= 5; dr++)
            for (int dc = -5; dc <= 5; dc++) {
                if (Math.abs(dc) <= 1 && Math.abs(dr) <= 1) continue;
                int c = col + dc, r = row + dr;
                if (c < 0 || r < 0 || c >= map.length || r >= map[c].length) continue;
                if (scene.getTileManager().getTiles()[map[c][r]].Colision()) continue;
                free.add(new int[]{c, r});
            }
        free.sort(java.util.Comparator.comparingInt(t -> Math.abs(t[0] - col) + Math.abs(t[1] - row)));
        ArrayList<int[]> picked = new ArrayList<>();
        for (int[] t : free) {
            if (picked.size() >= 4) break;
            boolean near = false;
            for (int[] q : picked)
                if (Math.abs(q[0] - t[0]) + Math.abs(q[1] - t[1]) < 3) near = true;
            if (!near) picked.add(t);
        }
        for (int[] t : picked) {
            scene.getCoordinates().add(red ? new RedSlime(scene, t[0], t[1]) : new Slime(scene, t[0], t[1]));
            scene.generateParticles(this, red ? Color.rgb(220, 40, 40) : Color.rgb(1, 200, 1));
        }
    }

    private void flee() {
        boolean moved = moveToward((int) fleeX, (int) fleeY, FLEE_SPEED);
        stuckFrames = moved ? 0 : stuckFrames + 1;

        if (Math.hypot(fleeX - cx(), fleeY - cy()) < 36 || stuckFrames > 20 || --timer <= 0) {
            state = State.HEAL;
            healTimer = 0;
        }
    }

    private void heal() {
        if (++healTimer % HEAL_EVERY == 0) {
            heal(1);
            if (health >= maxHealth) {
                enraged = true;
                state = State.CHASE;
            }
        }
    }

    @Override
    public void loseHP(int damage) {
        if (dying || finale) return;
        boolean wasHealing = state == State.HEAL;
        super.loseHP(damage);
        if (dying) {
            dying = false;
            startFinale();
            return;
        }
        if (state == State.DORMANT) state = State.CHASE;
        if (wasHealing) {
            enraged = true;
            state = State.RECOVER;
            timer = 30;
        }
    }

    @Override
    public void handleWeaponInteraction(Weapon w) {
        loseHP(w.getDamage());
        addEffects(w.getEffects());
    }

    @Override
    public void handleProjectiveInteraction(Projectives projectives) {
        loseHP(projectileDamage(projectives));
        addEffects(projectives.getEffects());
        projectives.uponHit(this);
    }

    @Override
    public void setHealth(int h) {
        super.setHealth(h);
        if (health * 2 <= maxHealth) fled = true;
        if (health * 4 <= maxHealth) fled2 = true;
    }

    private void die() {
        if (gone) return;
        gone = true;
        attacking = false;
        scene.generateParticles(this, Color.rgb(220, 40, 50));
        setDrop();
        dropItems();
        scene.getTrash().add(this);
        for (var c : scene.getCoordinates())
            if (c instanceof CoordinateToDraw.Entities.InteractiveTile.ArenaExit exit)
                exit.enable();
    }

    public void drawBossBar(GraphicsContext g) {
        if (state == State.DORMANT || dying || finale)
            return;
        int w = 560, h = 22, x = (960 - w) / 2, y = 576 - 52;
        g.setFill(Color.rgb(16, 10, 26, 0.9));
        g.fillRoundRect(x - 6, y - 30, w + 12, h + 40, 12, 12);
        g.setStroke(Color.rgb(236, 190, 70));
        g.setLineWidth(2);
        g.strokeRoundRect(x - 5, y - 29, w + 10, h + 38, 12, 12);
        g.setFill(Color.rgb(236, 190, 70));
        g.setFont(javafx.scene.text.Font.font("Monospaced", javafx.scene.text.FontWeight.BOLD, 16));
        g.fillText("THE CARRIER", x, y - 10);
        g.setFill(Color.rgb(40, 14, 22));
        g.fillRect(x, y, w, h);
        double filled = w * Math.max(0, health) / (double) maxHealth;
        g.setFill(state == State.HEAL ? Color.rgb(60, 200, 90) : Color.rgb(200, 36, 56));
        g.fillRect(x, y, filled, h);
        g.setFill(Color.rgb(255, 255, 255, 0.18));
        g.fillRect(x, y, filled, h / 3.0);
        g.setFill(Color.rgb(0, 0, 0, 0.6));
        for (int i = 1; i < 8; i++)
            g.fillRect(x + w * i / 8.0, y, 2, h);
    }

    @Override
    protected void setDrop() {
        double x = (double) worldX / res, y = (double) worldY / res + 1.3;
        for (int i = 0; i < 3; i++)
            dropItems.add(new CoinObject(x + 0.3 + 0.4 * i, y + (i % 2) * 0.3, scene));
        dropItems.add(new HeartObject(x + 0.4, y + 0.7, scene));
        dropItems.add(new HeartObject(x + 1.0, y + 0.7, scene));
    }

    @Override
    protected void toDraw(GraphicsContext g, int sx, int sy) {
        int ox = 0;
        if (finale && scene.gameState == enums.GameStates.CUTSCENESTATE && finStage < LAST_WORDS.length)
            ox = (tick / 2 % 2 == 0) ? -2 : 2;
        boolean winding = state == State.WINDUP_SWING || state == State.WINDUP_DASH;
        if (winding) ox = (tick / 2 % 2 == 0) ? -3 : 3;

        if (winding) {
            g.setFill(Color.rgb(255, 40, 40, 0.20 + 0.12 * Math.sin(tick * 0.6)));
            g.fillOval(sx - 14, sy + 6, SIZE + 28, SIZE + 18);
        } else if (state == State.HEAL) {
            g.setFill(Color.rgb(80, 255, 120, 0.16 + 0.08 * Math.sin(tick * 0.2)));
            g.fillOval(sx - 14, sy + 6, SIZE + 28, SIZE + 18);
        }

        boolean blink = !finale && hurtFrames > 0 && (hurtFrames / 4) % 2 == 0;
        if (blink) g.setGlobalAlpha(0.35);
        g.drawImage(finLevel > 0 ? setupPNG("Monsters/CarrierBoss_d" + finLevel) : stay_down, sx + ox, sy, SIZE, SIZE);
        if (blink) g.setGlobalAlpha(1.0);

        if (state == State.HEAL) {
            g.setFill(Color.rgb(120, 255, 150));
            for (int i = 0; i < 3; i++) {
                double t = ((tick + i * 20) % 60) / 60.0;
                g.fillRect(sx + 20 + i * 28, sy + 20 - t * 30, 6, 6);
            }
        }
        if (attacking) weapon.draw(g);

        if (finale && finStage >= LAST_WORDS.length) {
            double p = 1 - Math.max(0, finTimer) / 100.0;
            double r = 30 + p * 330;
            g.setFill(Color.rgb(255, 170, 50, 0.38 * (1 - p)));
            g.fillOval(sx + 48 - r, sy + 61 - r, 2 * r, 2 * r);
            double r2 = r * 0.6;
            g.setFill(Color.rgb(255, 245, 200, 0.45 * (1 - p)));
            g.fillOval(sx + 48 - r2, sy + 61 - r2, 2 * r2, 2 * r2);
        }
    }

    private static final String[] LAST_WORDS = {
            "BOSS::No... this is not over yet!",
            "BOSS::No... I was the one who was supposed to defeat you!",
            "BOSS::I only wanted what was best for those cats...",
            "BOSS::I could have brought some catnip..."};
    private boolean finale;
    private int finStage, finLevel, finTimer;

    private void startFinale() {
        finale = true;
        hurtFrames = 0;
        health = 0;
        attacking = false;
        weapon.reset();
        for (Coordinate c : scene.getCoordinates())
            if (c instanceof Slime)
                scene.getTrash().add(c);
        finStage = 0;
        finLevel = 0;
        speak();
    }

    private void speak() {
        ArrayList<String> lines = new ArrayList<>();
        lines.add(LAST_WORDS[finStage]);
        scene.playCutscene(lines, this::afterLine, this);
    }

    private void afterLine() {
        finStage++;
        finLevel = Math.min(finStage, 3);
        finTimer = finStage < LAST_WORDS.length ? 70 : 100;
        scene.setCameraFocus(this);
        scene.runScene(this::finaleTick);
    }

    private void finaleTick() {
        tick++;
        finTimer--;
        if (finTimer % 5 == 0)
            scene.generateParticles(this, finStage < LAST_WORDS.length ? Color.rgb(110, 110, 140) : Color.rgb(255, 170, 60));
        if (finStage >= LAST_WORDS.length) {
            if (finTimer == 20) scene.setFlash(1.0);
            if (finTimer <= 0) rescueCats();
            return;
        }
        if (finTimer <= 0) speak();
    }

    private void rescueCats() {
        scene.getCoordinates().remove(this);
        scene.setFlash(0.9);
        double bx = (double) worldX / res, by = (double) worldY / res;
        ArrayList<RescuedCat> cats = new ArrayList<>();
        cats.add(new RescuedCat(scene, bx - 0.2, by + 0.8, 0));
        cats.add(new RescuedCat(scene, bx + 0.5, by + 1.1, 1));
        cats.add(new RescuedCat(scene, bx + 1.2, by + 0.8, 2));
        scene.getCoordinates().addAll(cats);

        ArrayList<String> lines = new ArrayList<>();
        lines.add("TABBY::Thank you for saving us!");
        lines.add("SNOWY::Thank you for saving us!");
        lines.add("SHADOW::Thank you for saving us!");
        scene.playCutscene(lines, () -> fadeCats(cats), cats.get(1));
    }

    private void fadeCats(List<RescuedCat> cats) {
        scene.setCameraFocus(cats.get(1));
        int[] left = {100};
        scene.runScene(() -> {
            left[0]--;
            for (RescuedCat c : cats)
                c.fade(1 - left[0] / 100.0);
            if (left[0] <= 0) {
                scene.getCoordinates().removeAll(cats);
                scene.showEnd();
            }
        });
    }
}
