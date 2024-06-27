package enums;

public enum Resolutions {
    OriginalHeight(12),
    OriginalWidth(20),
    TileSize(calculateTileSize()),
    Height(calculateHeight()),
    Width(calculateWidth());
    private static final int OriginalTileSize = 16;
    private static final int Scale = 3;


    private final int value;
    Resolutions(int value) {
        this.value = value;
    }
    public int getValue() {
        return value;
    }

    private static int calculateTileSize() {
        return OriginalTileSize * Scale;
    }
    private static int calculateHeight() {
        return OriginalHeight.getValue() * calculateTileSize();
    }
    private static int calculateWidth() {
        return OriginalWidth.getValue() * calculateTileSize();
    }
}
