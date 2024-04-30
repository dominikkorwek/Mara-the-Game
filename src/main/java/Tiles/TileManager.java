package Tiles;

import enums.Resolutions;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.gra.GameScene;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Objects;

public class TileManager {
    private final Tiles[] tiles;
    private final int[][] mapNumber;
    private final GameScene scene;

    public TileManager(GameScene scene) {
        this.tiles = new Tiles[50];
        this.scene = scene;
        this.mapNumber = new int[(int)scene.getWorldCol()][(int) scene.getWorldRow()];

        loadTiles();
        loadMap();
    }
    public void loadTiles(){
        setup(0,"grass00",false);
        setup(1,"grass00",false);
        setup(2,"grass00",false);
        setup(3,"grass00",false);
        setup(4,"grass00",false);
        setup(5,"grass00",false);
        setup(6,"grass00",false);
        setup(7,"grass00",false);
        setup(8,"grass00",false);
        setup(9,"grass00",false);
        setup(10,"grass00",false);
        setup(11,"grass01",false);

        setup(12,"water00",true);
        setup(13,"water01",true);
        setup(14,"water02",true);
        setup(15,"water03",true);
        setup(16,"water04",true);
        setup(17,"water05",true);
        setup(18,"water06",true);
        setup(19,"water07",true);
        setup(20,"water08",true);
        setup(21,"water09",true);
        setup(22,"water10",true);
        setup(23,"water11",true);
        setup(24,"water12",true);
        setup(25,"water13",true);

        setup(26,"road00",false);
        setup(27,"road01",false);
        setup(28,"road02",false);
        setup(29,"road03",false);
        setup(30,"road04",false);
        setup(31,"road05",false);
        setup(32,"road06",false);
        setup(33,"road07",false);
        setup(34,"road08",false);
        setup(35,"road09",false);
        setup(36,"road10",false);
        setup(37,"road11",false);
        setup(38,"road12",false);

        setup(39,"earth",false);
        setup(40,"wall",true);
        setup(41,"tree",true);

    }

    public void loadMap(){
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/maps/map01.txt"))))) {
            int j =0;
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(" ");

                for (int i = 0; i < values.length; i++) {
                    mapNumber[i][j] = Integer.parseInt(values[i]);
                }
                j++;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void drawTiles(GraphicsContext g){
        int worldcol = 0;
        int worldrow = 0;

        while(worldcol< scene.getMaxTilesWorldCol() && worldrow < scene.getMaxTilesWorldCol()){

            int worldX =  worldcol * Resolutions.TileSize.getValue();
            int worldY = worldrow * Resolutions.TileSize.getValue();
            int ScreenX = worldX - scene.getScreenX();
            int ScreenY = worldY - scene.getScreenY();

            if (worldX >= scene.getScreenX() - Resolutions.TileSize.getValue() &&
                    worldX <= scene.getScreenX() + Resolutions.Width.getValue() &&
                worldY>= scene.getScreenY() - Resolutions.TileSize.getValue()&&
                    worldY <= scene.getScreenY() + Resolutions.Height.getValue())
                tiles[mapNumber[worldcol][worldrow]].draw(g,ScreenX,ScreenY);

            worldcol++;

            if(worldcol == scene.getMaxTilesWorldCol()){
                worldcol = 0;
                worldrow++;
            }
        }
    }
    public void setup(int index,String path, boolean collision){
        tiles[index] = new Tiles(collision, new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Tiles/" + path + ".png"))));
        tiles[index].tileImage = scaleImage(tiles[index].tileImage,Resolutions.TileSize.getValue(), Resolutions.TileSize.getValue());
    }

    public Tiles[] getTiles() {
        return tiles;
    }

    public int[][] getMapNumber() {
        return mapNumber;
    }

    public Image scaleImage(Image original, int width, int height){
        Canvas canvas = new Canvas(width,height);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.drawImage(original,0,0,width,height);

        return canvas.snapshot(null,null);
    }
}
