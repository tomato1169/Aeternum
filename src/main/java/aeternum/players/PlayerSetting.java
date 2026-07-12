package aeternum.players;


import lombok.Getter;

@Getter
public enum PlayerSetting {
    TRADE(0, "trade", true),
    BLOOD(1, "blood", false),
    VIM_PLAYER(2, "vimPlayer", false),
    DROP_WHITE(3, "dropWhite", false),
    DROP_GREEN(4, "dropGreen", false),
    DROP_BLUE(5, "dropBlue", false),
    DROP_PURPLE(6, "dropPurple", false),
    AUTO_RC(7, "autoRC", false),
    OPEN_CASES(8, "openCases", true),
    LIFTING_WHITE(9, "liftingWhite", false),
    LIFTING_GREEN(10, "liftingGreen", false),
    LIFTING_BLUE(11, "liftingBlue", false),
    LIFTING_PURPLE(12, "liftingPurple", false);

    private final int bitIndex;
    private final String dbKey;
    private final boolean defaultValue;

    PlayerSetting(int bitIndex, String dbKey, boolean defaultValue) {
        this.bitIndex = bitIndex;
        this.dbKey = dbKey;
        this.defaultValue = defaultValue;
    }

    public boolean getDefaultValue() { return defaultValue; }
}