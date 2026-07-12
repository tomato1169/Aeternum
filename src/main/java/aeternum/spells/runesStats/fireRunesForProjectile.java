package aeternum.spells.runesStats;

import aeternum.spells.enums.fireEffect;

public enum fireRunesForProjectile
{
    Exlosion("Взрыв", 1.5, 2,2,2);


    private String name;
    private double damage;
    private double cooldown;

    fireRunesForProjectile(String name, double damage, int cooldown, int i1, int i2) {
        this.name = name;
        this.damage = damage;
        this.cooldown = cooldown;
    }
}
