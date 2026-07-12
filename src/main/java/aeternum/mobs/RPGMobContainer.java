package aeternum.mobs;

import lombok.Getter;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

@Getter
public class RPGMobContainer {
    private static final Map<Integer, RPGMobContainer> templates = new ConcurrentHashMap<>(128);

    private final int id;
    private final String name;
    private final String type;
    private final int typeMob;
    private final int lvl;
    private final int damage;
    private final int magicdamage;
    private final int vampiric;
    private final int crithance;
    private final int armor;
    private final int magicarmor;
    private final int resistance;
    private final int health;
    private final int range;
    private final int BlackBlood;
    private final int focus;
    private final int focusburn;
    private final int focusregen;
    private final int attackspeed;
    private final String script;
    private final int speed;
    private final String skin;
    private final String ammunition;
    private final int patch;


    private RPGMobContainer(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.name = rs.getString("name");
        this.type = rs.getString("type");
        this.typeMob = rs.getInt("typeMob");
        this.lvl = rs.getInt("level");
        this.damage = rs.getInt("damage");
        this.magicdamage = rs.getInt("magicdamage");
        this.vampiric = rs.getInt("vampiric");
        this.crithance = rs.getInt("critchance");
        this.armor = rs.getInt("armor");
        this.magicarmor = rs.getInt("magicarmor");
        this.resistance = rs.getInt("resistance");
        this.range = rs.getInt("range");
        this.BlackBlood = rs.getInt("BlackBlood");
        this.focus = rs.getInt("focus");
        this.focusregen = rs.getInt("focusregen");
        this.focusburn = rs.getInt("focusburn");
        this.attackspeed = rs.getInt("attackspeed");
        this.script = rs.getString("script");
        this.speed = rs.getInt("speed");
        this.skin = rs.getString("skin");
        this.ammunition = rs.getString("ammunition");
        this.patch = rs.getInt("patch");
        this.health = rs.getInt("health");

        }

    public static void loadFromDB(ResultSet rs) throws SQLException {

        RPGMobContainer template = new RPGMobContainer(rs);
        templates.put(template.getId(), template);
    }

    public static RPGMobContainer getTemplate(int id) {
        return templates.get(id);
    }


}