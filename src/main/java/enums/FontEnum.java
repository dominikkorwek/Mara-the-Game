package enums;

public enum FontEnum {
    Algerian("/Font/ALGER.TTF");

    final String value;

    FontEnum(String s) {
        value = s;
    }

    public String getValue() {
        return value;
    }
}
