package org.example.gra;


import Colision.ColisionManager;
import CoordinateToDraw.Coordinate;
import CoordinateToDraw.CoordinateSetter;
import CoordinateToDraw.Entities.Entity;
import CoordinateToDraw.Entities.Player;
import KeyEventHandlers.MouseHandler;
import StatusEffect.DefaultEffect;
import CoordinateToDraw.Events.EventHandler;
import CoordinateToDraw.Events.EventTile;
import KeyEventHandlers.KeyMovingHandler;
import KeyEventHandlers.KeyHandler;
import CoordinateToDraw.Objects.DefaultObject;
import Sound.SoundManager;
import Tiles.TileManager;
import UI.UI;
import enums.GameStates;
import enums.Resolutions;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.util.ArrayList;


@SuppressWarnings("ALL")
public class GameScene extends Scene  implements Runnable{
    //          game running
    private Thread gameThread;
    private final GraphicsContext gc;
    private final Canvas canvas;
    public GameStates gameState;
    public Main main;

    //          map size
    private final int maxTilesWorldCol = 50, maxTilesWorldRow = 50;
    private final int worldCol = maxTilesWorldCol * Resolutions.TileSize.getValue();
    private final int worldRow = maxTilesWorldRow * Resolutions.TileSize.getValue();
    private int ScreenX , ScreenY;

    //          handlers and managers
    private final KeyMovingHandler moving = new KeyMovingHandler();
    private final KeyHandler pause = new KeyHandler(this);
    private final MouseHandler mouseHandler = new MouseHandler(this);
    private final TileManager tileManager = new TileManager(this);
    private final ColisionManager colisionManager = new ColisionManager(this,tileManager);
    private final CoordinateSetter coordinateSetter = new CoordinateSetter(this);
    private final SoundManager soundManager = new SoundManager();
    private final UI ui = new UI(this);
    private final EventHandler eventHandler = new EventHandler(this);

    //          entities, objects, ... ( Lists )
    private final Player player = new Player(moving, this);
    private final ArrayList<Entity> entities = new ArrayList<>();
    private final ArrayList<DefaultObject> defaultObjects = new ArrayList<>();
    private final ArrayList<EventTile> eventTiles = new ArrayList<>();
    private final ArrayList<Coordinate> allThingsToDraw = new ArrayList<>();



    public GameScene(StackPane parent, double height, double width, Main m){
        super(parent,width,height, Color.BLACK);

        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();
        parent.getChildren().add(canvas);

        this.addEventFilter(KeyEvent.ANY, moving);
        this.addEventFilter(KeyEvent.KEY_PRESSED,pause);
        this.addEventFilter(MouseEvent.MOUSE_CLICKED, mouseHandler);
        main = m;
    }
    public void startGame(){
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void setUpGame(){
        entities.add(player);

        coordinateSetter.setObjects();
        coordinateSetter.setNPCs();

        soundManager.playWorldMusic();
        eventHandler.setEvents();
        gameState = GameStates.PLAYSTATE;
    }

    @Override
    public void run() {
        while (gameThread != null) {
            Platform.runLater(() -> {
                update();
                paintComponent();
            });
            try {
                Thread.sleep(16); // Ogranicza pętlę do około 60 FPS
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void update(){
        if (gameState == GameStates.PLAYSTATE) {
            coordinateSetter.updateEntity();
            eventHandler.checkEvent();
        }
        if (gameState == GameStates.PAUSESTATE){

        }
    }

    public void paintComponent() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        tileManager.drawTiles(gc);
        eventHandler.draw(gc);

        coordinateSetter.draw(gc);

        ui.draw(gc);
    }

    public void updateScreenParameters(int x, int y){
        ScreenX = x;
        ScreenY = y;
    }

    public void checkTileCollision(Entity entity){
         colisionManager.checkTile(entity);
    }
    public int checkObjectCollision(Entity entity, boolean player){
        return colisionManager.checkObject(entity,player);
    }
    public int checkEntityCollision(Entity entity){
        return colisionManager.checkEntity(entity);
    }
    public void interactWithObject(Entity entity, int itemIndex){
        if(itemIndex < defaultObjects.size()){
            DefaultObject object = defaultObjects.get(itemIndex);
            object.handleObjectInteraction(entity);
        }
    }
    public void interactWithEntity(Entity entity, int entityIndex){
        if(entityIndex < entities.size()){
            Entity ent = entities.get(entityIndex);
            ent.handleEntityInteraction(entity);
        }
    }
    public void interactWithEffects(ArrayList<DefaultEffect> effects){
        ArrayList<DefaultEffect> trashEffects = new ArrayList<>();

        for (DefaultEffect e : effects) {
            if (e.update())
                trashEffects.add(e);
        }

        for (DefaultEffect e : trashEffects)
            effects.remove(e);
    }

    public void setDialogue(String s){
        ui.setDialogue(s);
    }
    public void deleteObject(DefaultObject object){
        defaultObjects.remove(object);
        allThingsToDraw.remove(object);
    }

    public void playSound(String path){
        soundManager.playSound(path);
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
    public ArrayList<DefaultObject> getObjects() {
        return defaultObjects;
    }
    public ArrayList<Entity> getEntities() {
        return entities;
    }
    public ArrayList<EventTile> getEventTiles() {
        return eventTiles;
    }
    public ArrayList<Coordinate> getAllThingsToDraw() {
        return allThingsToDraw;
    }
}
