package Map;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.CoordinateSetter;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import Map.Tiles.TileManager;
import enums.MapEnum;
import enums.Resolutions;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;

public class MapManager {
    private final Player player;
    private final HashMap<MapEnum,ArrayList<Coordinate>> saver = new HashMap<>();
    private final HashMap<MapEnum,Pair<Integer,Integer>> playerCor = new HashMap<>();
    private final CoordinateSetter coordinateSetter;
    private final TileManager tileManager;
    private MapEnum curNumber;

    public MapManager(TileManager t,CoordinateSetter c,Player player) {
        coordinateSetter = c;
        tileManager = t;

        this.player = player;
        curNumber = MapEnum.MAP01;
    }


    @SuppressWarnings("unchecked")
    public void setMap(MapEnum choice){
        saver.put(curNumber,(ArrayList<Coordinate>) coordinateSetter.getCoordinates().clone());
        playerCor.put(curNumber,new Pair<>(player.getWorldX(),player.getWorldY()+ Resolutions.TileSize.getValue()/3));

        curNumber = choice;
        coordinateSetter.getCoordinates().clear();

        if(saver.containsKey(choice)) {
            coordinateSetter.getCoordinates().addAll(saver.get(choice));
            player.setWorldX(playerCor.get(choice).getKey());
            player.setWorldY(playerCor.get(choice).getValue());
        }
        else coordinateSetter.setCoordinates(choice);

        tileManager.loadMap(choice.getValue());
    }
}
