package aeternum.spells.runesPacket;

import java.util.Map;

public class RuneDamageCalculator {

    public record RuneDamage(double baseDamage, double perLevelBonus) {

        public double calculate(int level) {
                return baseDamage * (1 + (level - 1) * perLevelBonus);
            }
        }

    private static final Map<String, RuneDamage> RUNE_DAMAGES = Map.of(
            "fireball.default", new RuneDamage(2, 0.1),    // 10 +10% за уровень
            "fireball.burn", new RuneDamage(2.0, 0.15),       // 2 +15% за уровень
            "fireball.explosion", new RuneDamage(50.0, 0.08), // 50 +8% за уровень
            "fireball.frailty", new RuneDamage(12.0, 0.12),   // 12 +12% за уровень
            "iceball.fastcast", new RuneDamage(5, 0.5)
    );

    public static double getDamage(String runeType, int level) {
        RuneDamage damage = RUNE_DAMAGES.get(runeType);
        return damage != null ? damage.calculate(level) : 1.0;
    }
}