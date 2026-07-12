package aeternum.items;

import lombok.Getter;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Material;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Getter
public class RPGItemContainer {

    private static final Map<Integer, RPGItemContainer> templates = new HashMap<>(1024);

    private final int id;
    private final Material material;
    private final int submaterial;
    private final String enchant;
    private final int enchantpower;
    private final String color;
    private final String name;
    private final int type;
    private final double attackSpeedType;
    private final int quality;
    private final int damage;
    private final int maxdamage;
    private final int attack;
    private final int maxattack;
    private final int focusburn;
    private final int focusregen;
    private final int returnArrow;
    private final int critchance;
    private final int vampiric;
    private final int speed;
    private final int dopDamage;
    private final int health;
    private final int armor;
    private final int IgnoringArmor;
    private final int shield;
    private final int dodge;
    private final int trueregeneration;
    private final int returnDamage;
    private final int focus;
    private final int typeWeapon;
    private final int attackSpeedBuff;
    private final int agility;
    private final int strength;
    private final int intelligence;
    private final String lore;
    private int itemprice;
    private String rune;
    private final String texture;
    private final int level;
    private final int itemlevel;
    private final int soulbound;
    private final int spellid;
    private final int hasMark;
    private final int recipe;
    private final int patch;


    private RPGItemContainer(ResultSet result) throws SQLException {
        this.id = result.getInt("id");
        this.material = Material.valueOf(result.getString("material"));
        this.submaterial = result.getInt("submaterial");
        this.enchant = result.getString("enchant");
        this.enchantpower = result.getInt("enchantpower");
        this.color = result.getString("color");
        this.name = result.getString("name");
        this.type = result.getInt("type");
        this.attackSpeedType = result.getFloat("attackSpeedBase");
        this.quality = result.getInt("quality");
        this.damage = result.getInt("damage");
        this.maxdamage = result.getInt("maxdamage");
        this.attack = result.getInt("magicdamage");
        this.maxattack = result.getInt("maxmagicdamage");
        this.critchance = result.getInt("critchance");
        this.vampiric = result.getInt("vampiric");
        this.IgnoringArmor = result.getInt("IgnoringArmor");
        this.focusburn = result.getInt("focusburn");
        this.focus = result.getInt("focus");
        this.speed = result.getInt("speed");
        this.health = result.getInt("health");
        this.armor = result.getInt("armor");
        this.shield = result.getInt("shield");
        this.dodge = result.getInt("dodge");
        this.focusregen = result.getInt("focusregen");
        this.dopDamage = result.getInt("dopDamage");
        this.attackSpeedBuff = result.getInt("attackSpeedBuff");
        this.returnDamage = result.getInt("returnDamage");
        this.trueregeneration = result.getInt("trueregeneration");
        this.typeWeapon = result.getInt("typeWeapon");
        this.returnArrow = result.getInt("returnArrow");
        this.agility = result.getInt("agility");
        this.strength = result.getInt("strength");
        this.intelligence = result.getInt("intelligence");
        this.lore = result.getString("lore");
        this.itemprice = result.getInt("itemprice");
        this.level = result.getInt("level");
        this.itemlevel = result.getInt("itemlevel");
        this.rune = result.getString("rune");
        this.soulbound = result.getInt("soulbound");
        this.spellid = result.getInt("spellid");
        this.hasMark = result.getInt("hasMark");
        this.recipe = result.getInt("recipe");
        this.patch = result.getInt("patch");
        this.texture = result.getString("texture");
    }

    public static void loadFromDB(ResultSet rs) throws SQLException {
        RPGItemContainer template = new RPGItemContainer(rs);
        templates.put(template.getId(), template);
    }

    public int getItemPrice() {
        if (this.type == 2)
            this.itemprice = calculateprice(2.25F);
        if (this.type == 3)
            this.itemprice = calculateprice(2.25F);
        return this.itemprice;
    }

    public static Map<Integer, RPGItemContainer> itemsForTemplates(){
        return templates;
    }

    public int calculateprice(float percent) {
        int value = 1;
        double levelModifier = 1.0D + this.itemlevel * 0.01D;
        value = (int)(value * (1.0D + this.itemlevel * 0.25D));
        value = (int)(value * levelModifier);
        value = (int)(value * percent);
        return value;
    }

    public static RPGItemContainer getTemplate(int id) {
        return templates.get(id);
    }


}
