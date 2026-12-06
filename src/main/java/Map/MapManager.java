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

    public void setMap(MapEnum choice){
        setMap(choice, player.getWorldX(), player.getWorldY() + Resolutions.TileSize.getValue()/3);
    }

    @SuppressWarnings("unchecked")
    public void setMap(MapEnum choice, int returnX, int returnY){
        saver.put(curNumber,(ArrayList<Coordinate>) coordinateSetter.getCoordinates().clone());
        playerCor.put(curNumber,new Pair<>(returnX, returnY));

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

    public java.util.Set<MapEnum> visited() {
        java.util.Set<MapEnum> set = new java.util.LinkedHashSet<>(saver.keySet());
        set.add(curNumber);
        return set;
    }

    public ArrayList<Coordinate> coordinatesOf(MapEnum m) {
        return m == curNumber ? coordinateSetter.getCoordinates() : saver.get(m);
    }

    public Pair<Integer, Integer> returnPosition(MapEnum m) {
        return playerCor.get(m);
    }

    public void restore(MapEnum current, java.util.Map<MapEnum, java.util.List<Coordinate>> maps,
                        java.util.Map<MapEnum, Pair<Integer, Integer>> returns) {
        saver.clear();
        playerCor.clear();
        for (var e : maps.entrySet())
            if (e.getKey() != current)
                saver.put(e.getKey(), new ArrayList<>(e.getValue()));
        playerCor.putAll(returns);

        curNumber = current;
        coordinateSetter.getCoordinates().clear();
        coordinateSetter.getCoordinates().addAll(maps.get(current));
        tileManager.loadMap(current.getValue());
    }

    public MapEnum getCurrent() {
        return curNumber;
    }
}
