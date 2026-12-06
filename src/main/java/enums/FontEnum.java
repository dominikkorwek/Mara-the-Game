package enums;

public enum FontEnum {
    Pixel("/Font/VT323-Regular.ttf");

    final String value;

    FontEnum(String s) {
        value = s;
    }

    public String getValue() {
        return value;
    }
}
