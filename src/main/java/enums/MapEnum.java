package enums;

public enum MapEnum {
    MAP01("/maps/map01.txt"),
    SHOP("/maps/map02.txt");

    private final String value;

    MapEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
