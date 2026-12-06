package Save;

import CoordinateToDraw.Coordinate;
import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import CoordinateToDraw.Entities.Moving.Monsters.Player;
import CoordinateToDraw.Entities.Moving.NPC.Merchant_NPC;
import CoordinateToDraw.Objects.assets.Openable.OpenableObject;
import CoordinateToDraw.Objects.assets.Pickable.*;
import CoordinateToDraw.Objects.assets.Pickable.Buyable.BuyableObject;
import CoordinateToDraw.Weapons.Axe;
import CoordinateToDraw.Weapons.Paws;
import CoordinateToDraw.Weapons.Sword;
import enums.DirectionEnum;
import enums.MapEnum;
import javafx.util.Pair;
import org.example.gra.GameScene;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class SaveManager {
    private static final Path FILE = Path.of(System.getProperty("user.home"), ".mara-the-game", "save.properties");
    private static final String SEP = "|";

    private SaveManager() {}

    public static boolean exists() {
        return Files.isRegularFile(FILE);
    }

    public static boolean save(GameScene scene) {
        try {
            Properties p = new Properties();
            Player pl = scene.getPlayer();
            var maps = scene.getMapManager();

            p.setProperty("version", "1");
            p.setProperty("map", maps.getCurrent().name());
            p.setProperty("px", String.valueOf(pl.getWorldX()));
            p.setProperty("py", String.valueOf(pl.getWorldY()));
            p.setProperty("dir", pl.getDirection().name());
            p.setProperty("hp", String.valueOf(pl.getHealth()));
            p.setProperty("maxhp", String.valueOf(pl.getMaxHealth()));
            p.setProperty("mana", String.valueOf(pl.getMana()));
            p.setProperty("maxmana", String.valueOf(pl.getMaxMana()));
            p.setProperty("coins", String.valueOf(pl.getCoins()));
            p.setProperty("laser", String.valueOf(pl.hasLaser()));
            p.setProperty("weapon", pl.getWeapon().getClass().getSimpleName());
            StringJoiner inv = new StringJoiner(",");
            for (PickableObject o : pl.getInventory()) inv.add(o.getClass().getSimpleName());
            p.setProperty("inv", inv.toString());

            StringJoiner visited = new StringJoiner(",");
            for (MapEnum m : maps.visited()) {
                visited.add(m.name());
                ArrayList<Coordinate> list = maps.coordinatesOf(m);
                if (m != maps.getCurrent()) {
                    Pair<Integer, Integer> r = maps.returnPosition(m);
                    if (r != null) p.setProperty("ret." + m.name(), r.getKey() + "," + r.getValue());
                }
                StringJoiner alive = new StringJoiner(SEP), hps = new StringJoiner(SEP),
                        opened = new StringJoiner(SEP), extra = new StringJoiner(SEP);
                for (Coordinate c : list) {
                    String id = c.getSpawnId();
                    if (id == null) {
                        if (c instanceof CoinObject || c instanceof HeartObject || c instanceof AxeObject || c instanceof CoordinateToDraw.Objects.assets.Pickable.TreatObject)
                            extra.add(c.getClass().getSimpleName() + "@" + c.getWorldX() + "," + c.getWorldY());
                        if (c instanceof Merchant_NPC mer) {
                            StringJoiner s = new StringJoiner(",");
                            for (BuyableObject b : mer.getInventory()) s.add(b.getClass().getSimpleName());
                            p.setProperty("merchant", s.toString());
                        }
                        continue;
                    }
                    if (c instanceof Monster mo && mo.getHealth() <= 0) continue;
                    alive.add(id);
                    if (c instanceof Monster mo && !(c instanceof Player)) hps.add(id + "=" + mo.getHealth());
                    if (c instanceof OpenableObject o && o.isOpened()) opened.add(id);
                    if (c instanceof Merchant_NPC mer) {
                        StringJoiner s = new StringJoiner(",");
                        for (BuyableObject b : mer.getInventory()) s.add(b.getClass().getSimpleName());
                        p.setProperty("merchant", s.toString());
                    }
                }
                p.setProperty("alive." + m.name(), alive.toString());
                p.setProperty("hp." + m.name(), hps.toString());
                p.setProperty("opened." + m.name(), opened.toString());
                p.setProperty("extra." + m.name(), extra.toString());
            }
            p.setProperty("visited", visited.toString());

            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                p.store(w, "Mara the Game save");
            }
            return true;
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean load(GameScene scene) {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            return false;
        }

        try {
            MapEnum current = MapEnum.valueOf(p.getProperty("map"));
            Map<MapEnum, List<Coordinate>> built = new LinkedHashMap<>();
            Map<MapEnum, Pair<Integer, Integer>> returns = new HashMap<>();
            var setter = scene.getCoordinateSetter();
            setter.setLoading(true);

            for (String name : split(p.getProperty("visited"), ",")) {
                MapEnum m = MapEnum.valueOf(name);
                scene.getCoordinates().clear();
                setter.setCoordinates(m);
                ArrayList<Coordinate> list = new ArrayList<>(scene.getCoordinates());

                Set<String> alive = new HashSet<>(split(p.getProperty("alive." + name), SEP));
                Map<String, Integer> hps = new HashMap<>();
                for (String s : split(p.getProperty("hp." + name), SEP)) {
                    String[] kv = s.split("=");
                    hps.put(kv[0], Integer.parseInt(kv[1]));
                }
                Set<String> opened = new HashSet<>(split(p.getProperty("opened." + name), SEP));

                list.removeIf(c -> c.getSpawnId() != null && !alive.contains(c.getSpawnId()));
                for (Coordinate c : list) {
                    String id = c.getSpawnId();
                    if (id == null) continue;
                    if (c instanceof Monster mo && hps.containsKey(id)) mo.setHealth(hps.get(id));
                    if (c instanceof OpenableObject o && opened.contains(id)) o.restoreOpened();
                    if (c instanceof Merchant_NPC mer && p.getProperty("merchant") != null) {
                        mer.getInventory().clear();
                        for (String s : split(p.getProperty("merchant"), ","))
                            if (item(s, scene) instanceof BuyableObject b) mer.getInventory().add(b);
                    }
                }
                for (String e : split(p.getProperty("extra." + name), SEP)) {
                    String[] a = e.split("@"), xy = a[1].split(",");
                    double tx = Integer.parseInt(xy[0]) / 48.0, ty = Integer.parseInt(xy[1]) / 48.0;
                    switch (a[0]) {
                        case "CoinObject" -> list.add(new CoinObject(tx, ty, scene));
                        case "HeartObject" -> list.add(new HeartObject(tx, ty, scene));
                        case "AxeObject" -> list.add(new AxeObject((int) Math.round(tx), (int) Math.round(ty), scene));
                        case "TreatObject" -> list.add(new CoordinateToDraw.Objects.assets.Pickable.TreatObject((int) Math.round(tx), (int) Math.round(ty), scene));
                    }
                }
                if (m == MapEnum.DUNGEON3 && list.stream().noneMatch(c -> c instanceof CoordinateToDraw.Entities.Moving.Monsters.CarrierBoss))
                    for (Coordinate c : list)
                        if (c instanceof CoordinateToDraw.Entities.InteractiveTile.ArenaExit exit) exit.enable();
                built.put(m, list);
                String ret = p.getProperty("ret." + name);
                if (ret != null) {
                    String[] xy = ret.split(",");
                    returns.put(m, new Pair<>(Integer.parseInt(xy[0]), Integer.parseInt(xy[1])));
                }
            }
            setter.setLoading(false);
            scene.getCoordinates().clear();
            scene.getMapManager().restore(current, built, returns);

            Player pl = scene.getPlayer();
            pl.restoreState(Integer.parseInt(p.getProperty("px")), Integer.parseInt(p.getProperty("py")),
                    DirectionEnum.valueOf(p.getProperty("dir")),
                    Integer.parseInt(p.getProperty("hp")), Integer.parseInt(p.getProperty("maxhp")),
                    Integer.parseInt(p.getProperty("mana")), Integer.parseInt(p.getProperty("maxmana")),
                    Integer.parseInt(p.getProperty("coins")), Boolean.parseBoolean(p.getProperty("laser")));
            pl.getInventory().clear();
            for (String s : split(p.getProperty("inv"), ","))
                if (item(s, scene) != null) pl.getInventory().add(item(s, scene));
            switch (p.getProperty("weapon", "Sword")) {
                case "Axe" -> pl.setWeapon(new Axe(pl, scene));
                case "Paws" -> pl.setWeapon(new Paws(pl, scene));
                default -> pl.setWeapon(new Sword(pl, scene));
            }
            return true;
        } catch (RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static PickableObject item(String name, GameScene scene) {
        return switch (name) {
            case "PawObject" -> new PawObject(scene);
            case "KeyObject" -> new KeyObject(-1, -1, scene);
            case "SocksObject" -> new SocksObject(-1, -1, scene);
            case "TreatObject" -> new TreatObject(-1, -1, scene);
            case "SwordObject" -> new SwordObject(-1, -1, scene);
            case "AxeObject" -> new AxeObject(-1, -1, scene);
            default -> null;
        };
    }

    private static List<String> split(String s, String sep) {
        if (s == null || s.isEmpty()) return List.of();
        return Arrays.asList(s.split(sep.equals("|") ? "\\|" : sep));
    }
}
