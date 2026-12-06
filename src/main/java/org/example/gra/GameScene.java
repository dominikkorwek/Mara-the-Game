package org.example.gra;

import Colision.ColisionManager;
import CoordinateToDraw.Coordinate;
import CoordinateToDraw.CoordinateSetter;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.EntityInteract;
import CoordinateToDraw.Entities.InteractiveTile.InteractiveTile;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Entities.Moving.NPC.NPC;
import CoordinateToDraw.Entities.ProjectiveInteract;
import CoordinateToDraw.Entities.Projectives.Projectives;
import CoordinateToDraw.Entities.WeaponInteract;
import CoordinateToDraw.Particles.Particle;
import CoordinateToDraw.Weapons.Weapon;
import Map.MapManager;
import Pathfind.PathfindManager;
import StatusEffect.DefaultEffect;
import CoordinateToDraw.Events.EventTile;
import KeyEventHandlers.KeyMovingHandler;
import KeyEventHandlers.KeyHandler;
import CoordinateToDraw.Objects.DefaultObject;
import Sound.SoundManager;
import Map.Tiles.TileManager;
import UI.UI;
import enums.GameStates;
import enums.MapEnum;
import enums.Resolutions;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

@SuppressWarnings("ALL")
public class GameScene extends Scene {
    private AnimationTimer gameLoop;
    private final GraphicsContext gc;
    private final Canvas canvas;
    public GameStates gameState;
    public SceneHandler sceneHandler;

    private final int maxTilesWorldCol = 50, maxTilesWorldRow = 50;
    private final int worldCol = maxTilesWorldCol * Resolutions.TileSize.getValue();
    private final int worldRow = maxTilesWorldRow * Resolutions.TileSize.getValue();
    private int ScreenX , ScreenY;
    private final RainEffect rain = new RainEffect(Resolutions.Width.getValue(), Resolutions.Height.getValue());
    private final NightLight nightLight = new NightLight(Resolutions.Width.getValue(), Resolutions.Height.getValue());

    private final KeyMovingHandler moving = new KeyMovingHandler();
    private final KeyHandler pause = new KeyHandler(this);
    private final TileManager tileManager = new TileManager(this);
    private final ColisionManager colisionManager = new ColisionManager(this,tileManager);
    private final PathfindManager pathfindManager = new PathfindManager(this);
    private final CoordinateSetter coordinateSetter = new CoordinateSetter(this);
    private final SoundManager soundManager = new SoundManager();
    private final UI ui;
    private final MapManager mapManager;

    private final Player player = new Player(moving, this);
    private final ArrayList<EventTile> eventTiles = new ArrayList<>();
    private final ArrayList<Coordinate> trash = new ArrayList<>();

    public GameScene(StackPane parent, double height, double width, SceneHandler scenehandler){
        super(parent,width*Resolutions.WindowScale,height*Resolutions.WindowScale, Color.BLACK);

        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        canvas.setScaleX(Resolutions.WindowScale);
        canvas.setScaleY(Resolutions.WindowScale);
        parent.getChildren().add(canvas);

        this.addEventFilter(KeyEvent.ANY, moving);
        this.addEventFilter(KeyEvent.KEY_PRESSED,pause);
        sceneHandler = scenehandler;
        ui = new UI(this,gc,moving);
        mapManager = new MapManager(tileManager,coordinateSetter,player);
    }

    public void startGame(){
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (sceneHandler.stage.getScene() != GameScene.this) {
                    stop();
                    return;
                }
                update();
                paintComponent();
            }
        };
        gameLoop.start();
    }

    public void setUpGame(){
        coordinateSetter.setCoordinates(MapEnum.MAP01);
        tileManager.loadMap(MapEnum.MAP01.getValue());

        soundManager.playWorldMusic();
        gameState = GameStates.PLAYSTATE;
    }

    public void update(){
        ui.update();
        if (gameState == GameStates.PLAYSTATE)
            coordinateSetter.updateEntity();
        else if (gameState == GameStates.CUTSCENESTATE && sceneTick != null)
            sceneTick.run();
        updateCamera();
    }

    public void paintComponent() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        tileManager.drawTiles(gc);
        coordinateSetter.draw(gc);
        MapEnum current = mapManager.getCurrent();
        if (current == MapEnum.MAP01)
            rain.drawFrame(gc);
        if (current == MapEnum.MAP01 || current == MapEnum.DUNGEON || current == MapEnum.DUNGEON2)
            nightLight.draw(gc, Resolutions.Width.getValue()/2 - 24, Resolutions.Height.getValue()/2 - 24,
                    player.getDirection(), player.hasLaser(), current != MapEnum.MAP01, fireballGlows());
        if (flash > 0) {
            gc.setFill(Color.rgb(255, 250, 235, Math.min(1, flash)));
            gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            flash -= 0.025;
        }
        for (Coordinate c : getCoordinates())
            if (c instanceof CoordinateToDraw.Entities.Moving.Monsters.CarrierBoss boss)
                boss.drawBossBar(gc);
        ui.draw();
    }

    private java.util.List<double[]> fireballGlows(){
        java.util.List<double[]> glows = new java.util.ArrayList<>();
        for (Coordinate c : new ArrayList<>(getCoordinates()))
            if (c instanceof CoordinateToDraw.Entities.Projectives.FireBall f)
                glows.add(new double[]{f.getWorldX() - ScreenX + 24, f.getWorldY() - ScreenY + 24});
        return glows;
    }

    private static final RadialGradient DARKNESS = new RadialGradient(0, 0, 0, 0, 440, false, CycleMethod.NO_CYCLE,
            new Stop(0.0, Color.rgb(8, 6, 16, 0.0)), new Stop(0.4, Color.rgb(8, 6, 16, 0.0)),
            new Stop(1.0, Color.rgb(8, 6, 16, 0.86)));

    private void drawDarkness(){
        int cx = Resolutions.Width.getValue()/2 - 24, cy = Resolutions.Height.getValue()/2 - 24;
        gc.save();
        gc.translate(cx, cy);
        gc.setFill(DARKNESS);
        gc.fillRect(-cx, -cy, canvas.getWidth(), canvas.getHeight());
        gc.restore();
    }

    public void generateParticles(Entity ent, Color color){
        Particle p1 = new Particle(this, color,ent, -4, 10);
        getCoordinates().add(p1);
        Particle p2 = new Particle(this, color,ent, 4, 10);
        getCoordinates().add(p2);
        Particle p3 = new Particle(this, color,ent, 2, 8);
        getCoordinates().add(p3);
    }

    public void updateScreenParameters(int x, int y){
        if (cameraFocus != null || cameraReturning)
            return;
        ScreenX = x;
        ScreenY = y;
    }

    private Coordinate cameraFocus;
    private boolean cameraReturning = false;

    private void updateCamera(){
        if (cameraFocus == null && !cameraReturning)
            return;
        int w = Resolutions.Width.getValue(), h = Resolutions.Height.getValue(), res = Resolutions.TileSize.getValue();
        double tx, ty;
        if (cameraFocus != null) {
            tx = cameraFocus.getWorldX() + res - (w / 2.0 - res / 2.0);
            ty = cameraFocus.getWorldY() + res * 1.27 - (h / 2.0 - res / 2.0);
        } else {
            tx = player.getWorldX() - (w / 2.0 - res);
            ty = player.getWorldY() - (h / 2.0 - res);
        }
        ScreenX += (int) Math.round((tx - ScreenX) * 0.07);
        ScreenY += (int) Math.round((ty - ScreenY) * 0.07);
        if (cameraReturning && Math.abs(tx - ScreenX) < 3 && Math.abs(ty - ScreenY) < 3) {
            ScreenX = (int) tx;
            ScreenY = (int) ty;
            cameraReturning = false;
        }
    }

    public void checkTileCollision(Entity entity){
         colisionManager.checkTile(entity);
    }

    public void checkEvent(){
            getCoordinates().stream()
                    .filter(e -> e instanceof EventTile)
                    .filter(e -> colisionManager.hit((EventTile) e,player))
                    .forEach(e -> ((EventTile) e).hit(player));
    }

    public void checkObjectCollision(Entity entity){
        ArrayList<Coordinate> cor = colisionManager.checkAnyHit(entity);
        for (Coordinate c : cor)
            if (c instanceof DefaultObject)
                ((DefaultObject) c).handleObjectInteraction(entity);
    }

    public void checkEntityCollision(Entity entity){
        ArrayList<Coordinate> cor = colisionManager.checkAnyHit(entity);

        for (Coordinate c : cor)
            if (c instanceof EntityInteract)
                ((EntityInteract) c).handleEntityInteraction(entity);
    }

    public void checkWeaponCollision(Weapon weapon, Monster entity){
        ArrayList<Coordinate> cor = colisionManager.checkAnyHit(weapon);

        for (Coordinate c : cor)
            if (c instanceof WeaponInteract && !(entity == c) && weapon.registerHit(c))
                ((WeaponInteract) c).handleWeaponInteraction(weapon);
    }

    public void checkProcjectiveCollision(Projectives projectives){
        ArrayList<Coordinate> cor = colisionManager.checkAnyHit(projectives);

        for (Coordinate c : cor) {
            if (c == projectives.getUser())
                continue;
            if (c instanceof Projectives other && other.getUser() == projectives.getUser())
                continue;

            if (c instanceof ProjectiveInteract) {
                projectives.hit((Entity) c);
                ((ProjectiveInteract) c).handleProjectiveInteraction(projectives);
            }
            else if (c instanceof InteractiveTile t && t.isColisionWithEntities())
                delete(projectives);
        }
    }

    public ArrayList<Coordinate> checkAreaCollision(NPC entity){
        return colisionManager.checkAreaHit(entity);
    }

    public void interactWithEffects(@NotNull ArrayList<DefaultEffect> effects){
        ArrayList<DefaultEffect> trashEffects = new ArrayList<>();

        for (DefaultEffect e : effects)
            if (e.update())
                trashEffects.add(e);

        for (DefaultEffect e : trashEffects)
            effects.remove(e);
    }

    public void setDialogue(ArrayList<String> s, String speaker, Image portrait){
        ui.setDialogue(s, speaker, portrait);
    }

    private Runnable afterDialogue;
    private Runnable sceneTick;
    private double flash = 0;

    public void runScene(Runnable tick){
        sceneTick = tick;
        gameState = GameStates.CUTSCENESTATE;
    }

    public void setCameraFocus(Coordinate focus){
        cameraFocus = focus;
        cameraReturning = false;
    }

    public void setFlash(double value){
        flash = value;
    }

    public void showEnd(){
        sceneTick = null;
        if (sceneHandler != null)
            sceneHandler.changeToEnd();
    }

    public void playCutscene(ArrayList<String> lines, Runnable after, Coordinate focus){
        boolean keepCamera = cameraFocus != null || cameraReturning;
        afterDialogue = after;
        cameraFocus = focus;
        cameraReturning = false;
        if (!keepCamera) {
            snapCameraToPlayer();
        }
        gameState = GameStates.DIALOGUESTATE;
        ui.setDialogue(lines, "", null);
    }

    private void snapCameraToPlayer() {
        ScreenX = player.getWorldX() - (Resolutions.Width.getValue() - Resolutions.TileSize.getValue() * 2) / 2;
        ScreenY = player.getWorldY() - (Resolutions.Height.getValue() - Resolutions.TileSize.getValue() * 2) / 2;
    }

    public Runnable takeAfterDialogue(){
        Runnable r = afterDialogue;
        afterDialogue = null;
        if (cameraFocus != null) {
            cameraFocus = null;
            cameraReturning = true;
        }
        return r;
    }

    public void delete(Coordinate entity){
        trash.add(entity);
    }

    public void playSound(String path){
        soundManager.playSound(path);
    }

    public void changeMap(MapEnum choice){
        mapManager.setMap(choice);
    }

    public void changeMap(MapEnum choice, int returnX, int returnY){
        mapManager.setMap(choice, returnX, returnY);
    }

    public void startAtBossEntrance(){
        changeMap(MapEnum.DUNGEON2);
        player.setWorldX(42 * Resolutions.TileSize.getValue());
        player.setWorldY(34 * Resolutions.TileSize.getValue());
    }

    public MapEnum getCurrentMap(){
        return mapManager.getCurrent();
    }

    public int getMaxTilesWorldCol() {
        return maxTilesWorldCol;
    }
    public int getWorldCol() {
        return worldCol;
    }
    public int getWorldRow() {
        return worldRow;
    }
    public int getScreenX() {
        return ScreenX;
    }
    public int getScreenY() {
        return ScreenY;
    }
    public Player getPlayer() {
        return player;
    }
    public ArrayList<Coordinate> getCoordinates() {
        return coordinateSetter.getCoordinates();
    }
    public ArrayList<Coordinate> getTrash() {
        return trash;
    }
    public UI getUi() {
        return ui;
    }
    public KeyMovingHandler getMoving() {
        return moving;
    }

    public MapManager getMapManager() {
        return mapManager;
    }

    public CoordinateSetter getCoordinateSetter() {
        return coordinateSetter;
    }

    public TileManager getTileManager() {
        return tileManager;
    }

    public PathfindManager getPathfindManager() {
        return pathfindManager;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }
}
