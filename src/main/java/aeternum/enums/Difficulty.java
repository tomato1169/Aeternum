package aeternum.enums;

import lombok.Getter;
import org.bukkit.Color;

@Getter
public enum Difficulty {

    START("Стартовая", "§6",0),
    EASY("Легкая", "§6", 1),
    MEDIUM("Средняя", "§6", 2),
    HARD("Сложная", "§6", 3),
    INSANE("Безумная", "§6", 4);

    private final String displayName;
    private final String color;

    private final int champion;

    Difficulty(String displayName, String color, int champion) {
        this.displayName = displayName;
        this.color = color;
        this.champion = champion;
    }
}
