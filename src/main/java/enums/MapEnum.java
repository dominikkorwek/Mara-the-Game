package enums;

public enum MapEnum {
    MAP01("/maps/map01.txt"),
    SHOP("/maps/map02.txt"),
    DUNGEON("/maps/map03.txt"),
    DUNGEON2("/maps/map04.txt"),
    DUNGEON3("/maps/map05.txt");

    private final String value;

    MapEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
