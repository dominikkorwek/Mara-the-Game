package org.example.gra;


import Colision.ColisionManager;
import CoordinateToDraw.Coordinate;
import CoordinateToDraw.CoordinateSetter;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.EntityInteract;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Entities.Moving.NPC.NPC;
import CoordinateToDraw.Entities.ProjectiveInteract;
import CoordinateToDraw.Entities.Projectives.Projectives;
import CoordinateToDraw.Entities.WeaponInteract;
import CoordinateToDraw.Particles.Particle;
import CoordinateToDraw.Weapons.Weapon;
import Map.MapManager;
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
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;


@SuppressWarnings("ALL")
public class GameScene extends Scene  implements Runnable{
    //          game running
    private Thread gameThread;
    private final GraphicsContext gc;
    private final Canvas canvas;
    public GameStates gameState;
    public SceneHandler sceneHandler;

    //          map size
    private final int maxTilesWorldCol = 50, maxTilesWorldRow = 50;
    private final int worldCol = maxTilesWorldCol * Resolutions.TileSize.getValue();
    private final int worldRow = maxTilesWorldRow * Resolutions.TileSize.getValue();
    private int ScreenX , ScreenY;

    //          handlers and managers
    private final KeyMovingHandler moving = new KeyMovingHandler();
    private final KeyHandler pause = new KeyHandler(this);
    private final TileManager tileManager = new TileManager(this);
    private final ColisionManager colisionManager = new ColisionManager(this,tileManager);
    private final CoordinateSetter coordinateSetter = new CoordinateSetter(this);
    private final SoundManager soundManager = new SoundManager();
    private final UI ui;
    private final MapManager mapManager;

    //          entities, objects, ... ( Lists )
    private final Player player = new Player(moving, this);
    private final ArrayList<EventTile> eventTiles = new ArrayList<>();
    private final ArrayList<Coordinate> trash = new ArrayList<>();


    public GameScene(StackPane parent, double height, double width, SceneHandler scenehandler){
        super(parent,width,height, Color.BLACK);

        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();
        parent.getChildren().add(canvas);

        this.addEventFilter(KeyEvent.ANY, moving);
        this.addEventFilter(KeyEvent.KEY_PRESSED,pause);
        sceneHandler = scenehandler;
        ui = new UI(this,gc,moving);
        mapManager = new MapManager(tileManager,coordinateSetter,player);
    }

    public void startGame(){
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void setUpGame(){
        coordinateSetter.setCoolrinatesMain();
        tileManager.loadMap(MapEnum.MAP01.getValue());

        soundManager.playWorldMusic();
        gameState = GameStates.PLAYSTATE;
    }


    @Override
    public void run() {
        while (sceneHandler.stage.getScene() == this) {
            Platform.runLater(() -> {
                update();
                paintComponent();
            });
            try {
                Thread.sleep(16); // Ogranicza pętlę do około 60 FPS
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void update(){
        ui.update();
        if (gameState == GameStates.PLAYSTATE)
            coordinateSetter.updateEntity();

    }

    public void paintComponent() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        tileManager.drawTiles(gc);
        coordinateSetter.draw(gc);
        ui.draw();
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
        ScreenX = x;
        ScreenY = y;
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
            if (c instanceof WeaponInteract && !(entity == c))
                ((WeaponInteract) c).handleWeaponInteraction(weapon);
    }

    public void checkProcjectiveCollision(Projectives projectives){
        ArrayList<Coordinate> cor = colisionManager.checkAnyHit(projectives);

        for (Coordinate c : cor)
            if (c instanceof ProjectiveInteract) {
                projectives.handleEntityInteraction((Entity) c);
                ((ProjectiveInteract) c).handleProjectiveInteraction(projectives);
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

    public void setDialogue(ArrayList<String> s){
        ui.setDialogue(s);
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


    //          getters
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

    public TileManager getTileManager() {
        return tileManager;
    }
}
