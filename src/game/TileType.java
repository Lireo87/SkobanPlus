package game;

// Enum représentant tous les types de cases possibles
public enum TileType {
    WALL('#'),
    FIXED('X'),
    LIGHT('o'),
    SLIDING('O'),
    ENERGY('*'),
    GOAL('.'),
    PLAYER('@'),
    EMPTY(' '),
    BATTERY('+'),
    EXPLOSIVE('E');

    public final char symbol;

    TileType(char symbol) {
        this.symbol = symbol;
    }

    public static TileType fromChar(char c) {
        for (var t : values()) {
            if (t.symbol == c) {
                return t;
            }
        }
        return EMPTY;
    }
}
