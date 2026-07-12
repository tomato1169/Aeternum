package aeternum.enums;

import java.util.Arrays;

public enum ItemType {
    REGULAR(1),      // Обычные предметы: только id и amount
    WEAPON(2),       // Оружие: урон, крит и т.д.
    ARMOR(3),        // Броня: здоровье, броня и т.д.
    CONSUMABLE(4),// Зелья и т.д.
    RUNE(5);   // Руны.

    private final int id;
    ItemType(int id) { this.id = id; }
    public int getId() { return id; }

    public static ItemType getById(int id) {
        return Arrays.stream(values())
                .filter(type -> type.id == id)
                .findFirst()
                .orElse(REGULAR);
    }
}