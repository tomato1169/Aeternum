package aeternum.mobs;

import aeternum.players.playerInfo;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.entity.Entity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class ActiveMob {

    private final UUID uniqueId;
    private final RPGMobContainer template;
    private int currentMaxHealth;
    private int currentHealth;
    private int currentFocus;
    private int currentMaxfocus;
    private int currentFocusburn;
    private int currentFocusregen;
    private int currentShield;
    private int currentArmor;
    private int currentAttack;
    private int attackSpeed;
    private int glitch;
    private int currentmagicdamage;
    private int critchance;
    private int vampiric;
    private final Location spawnLocation;
    private transient LivingEntity entity;
    private playerInfo player;
    private int champion;
    private String visibleTo;
    private long lastAttackTime;
    private int typeMob;
    private int targetCount;

    private Map<String, Long> buffs = new HashMap<>();

    private Map<String, Long> debuffs = new HashMap<>();

    private Map<String, String> debuffPlayer = new HashMap<>();

    private final Map<Player, Integer> attackers = new HashMap<>();

    public ActiveMob(RPGMobContainer template, Location spawnLocation, Entity entity, int champion) {
        this.uniqueId = entity.getUUID();
        this.entity = (LivingEntity) entity.getBukkitEntity();
        this.template = template;
        this.currentAttack = template.getDamage();
        this.currentMaxHealth = calculateHealth(template.getHealth(), template.getLvl(), champion);
        this.currentHealth = this.currentMaxHealth;
        this.currentMaxfocus = calculateMana(template.getFocus(), template.getLvl(), champion);
        this.currentFocus = this.currentMaxfocus;
        this.currentFocusregen = template.getFocusregen();
        this.currentFocusburn = template.getFocusburn();
        this.spawnLocation = spawnLocation;
        this.champion = champion;
        this.attackSpeed = template.getAttackspeed();
        this.critchance = template.getCrithance();
        this.vampiric = template.getVampiric();
        this.currentShield = template.getResistance();
        this.currentArmor = template.getArmor();
        this.visibleTo = null;
        this.lastAttackTime = 0;
        this.targetCount = 0;
        this.typeMob = template.getTypeMob();
        this.glitch = switch (typeMob) {
            case 0 -> 10; // 7.5% обычный моб
            case 1 -> 15; // 12.5% красный моб
            case 2 -> 25; // 25% босс
            default -> throw new IllegalStateException("Unexpected value: " + typeMob);
        };
    }

    public void setLastAttackTime(Long attackTime){
        this.lastAttackTime = attackTime;
    }

    public double getGlitch(){
        return this.glitch <= 0 ? 0 : this.glitch * 0.005;
    }

    public Player getVisibleTo() {
        if (this.visibleTo == null)
            return null;
        return Bukkit.getPlayer(this.visibleTo);
    }

    public int calculateHealth(int baseHealth, int mobLevel, int champion) {
        double randomFactor = 0.9 + 0.4 * Math.random();
        return (int)(baseHealth * randomFactor) * champion;
    }

    public int calculateMana(int baseMana, int mobLevel, int champion) {
        double randomFactor = 0.8 + 0.4 * Math.random();

        return (int)(baseMana * randomFactor) * champion;
    }
}
