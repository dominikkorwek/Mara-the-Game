package Map.Tiles;

import enums.Resolutions;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import org.example.gra.GameScene;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class TileManager {
    protected final int res = Resolutions.TileSize.getValue();
    private final Tiles[] tiles;
    private final int[][] mapNumber;
    private final GameScene scene;
    private Image mapImage;

    public TileManager(GameScene scene) {
        this.tiles = new Tiles[64];
        this.scene = scene;
        this.mapNumber = new int[(int)scene.getWorldCol()][(int) scene.getWorldRow()];

        loadTiles();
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

        setup(43,"floor01",false);
        setup(44,"table01",true);

        setup(45,"tree2",true);
        setup(46,"tree3",true);
        setup(47,"tree4",true);
        setup(48,"tree5",true);

        setup(49,"dungeon_floor",false);
        setup(50,"dungeon_floor2",false);
        setup(51,"dungeon_wall",true);
        setup(52,"dungeon_rock",true);
        setup(53,"stairs_down",false);
        setup(54,"stairs_up",false);
        setup(55,"dungeon_stairs_down",false);

        setup(56,"hell_floor",false);
        setup(57,"hell_floor2",false);
        setup(58,"hell_wall",true);
        setup(59,"hell_rock",true);

        setup(60,"hell_hole0",false);
        setup(61,"hell_hole1",false);
        setup(62,"hell_hole2",false);
        setup(63,"hell_hole3",false);
    }

    public void loadMap(String path){
        mapImage = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(path))))) {
            int j =0;
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(" ");

                for (int i = 0; i < values.length; i++)
                    mapNumber[i][j] = Integer.parseInt(values[i]);

                j++;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void drawTiles(GraphicsContext g){
        if (mapImage == null)
            mapImage = renderMap();
        g.drawImage(mapImage, -scene.getScreenX(), -scene.getScreenY());
    }

    private final Map<Integer, Image> treeTops = new HashMap<>();

    public void drawTreesInFront(GraphicsContext g, int worldX, int worldY){
        for (int col = Math.floorDiv(worldX, res); col <= Math.floorDiv(worldX + res - 1, res); col++)
            for (int row = Math.floorDiv(worldY, res) + 1; row <= Math.floorDiv(worldY + res - 1, res); row++) {
                if (col < 0 || row < 0 || col >= mapNumber.length || row >= mapNumber[col].length
                        || mapNumber[col][row] != TREE)
                    continue;
                g.drawImage(treeTop(visibleTile(col,row)), col*res - scene.getScreenX(), row*res - scene.getScreenY());
            }
    }

    private Image treeTop(int index){
        return treeTops.computeIfAbsent(index, i -> {
            String name = i == TREE ? "tree" : "tree" + (i - 43);
            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/Tiles/" + name + "_top.png")));
            return scaleTransparent(img);
        });
    }

    private Image scaleTransparent(Image small){
        WritableImage big = new WritableImage(res, res);
        for (int x = 0; x < res; x++)
            for (int y = 0; y < res; y++)
                big.getPixelWriter().setArgb(x, y, small.getPixelReader()
                        .getArgb((int) (x * small.getWidth() / res), (int) (y * small.getHeight() / res)));
        return big;
    }

    private Image renderMap(){
        int size = scene.getMaxTilesWorldCol();
        WritableImage image = new WritableImage(size * res, size * res);
        int[] pixels = new int[res * res];

        for (int col = 0; col < size; col++)
            for (int row = 0; row < size; row++) {
                tiles[visibleTile(col,row)].tileImage.getPixelReader()
                        .getPixels(0, 0, res, res, PixelFormat.getIntArgbInstance(), pixels, 0, res);
                image.getPixelWriter()
                        .setPixels(col * res, row * res, res, res, PixelFormat.getIntArgbInstance(), pixels, 0, res);
            }
        return image;
    }

    private static final int TREE = 41;
    private static final int[] TREE_VARIANTS = {TREE, TREE, TREE, 45, 45, 45, 46, 47, 48};

    private int visibleTile(int col, int row){
        int number = mapNumber[col][row];
        if (number != TREE)
            return number;
        int hash = (col * 73856093) ^ (row * 19349663);
        return TREE_VARIANTS[Math.floorMod(hash >>> 4, TREE_VARIANTS.length)];
    }

    public void setup(int index,String path, boolean collision){
        tiles[index] = new Tiles(collision, new Image(Objects.requireNonNull(getClass().getResourceAsStream(STR."/images/Tiles/\{path}.png"))));
        tiles[index].tileImage = scaleImage(tiles[index].tileImage,res, res);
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
        g.setImageSmoothing(false);
        g.drawImage(original,0,0,width,height);

        return canvas.snapshot(null,null);
    }
}
