package aeternum.items;

import aeternum.Aeternum;
import aeternum.players.playerInfo;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class RPGItem
{

    public ItemStack getRPGItem(int id, int enchant, int count, int mark, int markpower,
                                int scaleAtStrength, int scaleAtAgility, int scaleAtIntelligence,
                                playerInfo p) {

        RPGItemContainer RPGI = RPGItemContainer.getTemplate(id);

        int type = RPGI.getType();
        String name = RPGI.getName();
        int quality = RPGI.getQuality();
        double attackSpeed = RPGI.getAttackSpeedType();
        int damage = RPGI.getDamage();
        int maxdamage = RPGI.getMaxdamage();
        int attack = RPGI.getAttack();
        int maxattack = RPGI.getMaxattack();
        int critchance = RPGI.getCritchance();
        int vampiric = RPGI.getVampiric();
        int ignorarmor = RPGI.getIgnoringArmor();
        int focusburn = RPGI.getFocusburn();
        int health = RPGI.getHealth();
        int armor = RPGI.getArmor();
        int shield = RPGI.getShield();
        int dodge = RPGI.getDodge();
        int trueregeneration = RPGI.getTrueregeneration();
        int attackSpeedBuff = RPGI.getAttackSpeedBuff();
        int returnArrow = RPGI.getReturnArrow();
        int itemprice = RPGI.getItemPrice();
        int level = RPGI.getLevel();
        int speed = RPGI.getSpeed();
        int itemlevel = RPGI.getItemlevel();
        int typeWeapon = RPGI.getTypeWeapon();
        int soulbound = RPGI.getSoulbound();
        int dopDamage = RPGI.getDopDamage();
        int returnDamage = RPGI.getReturnDamage();
        int strength = RPGI.getStrength();
        int agility = RPGI.getAgility();
        int intelligence = RPGI.getIntelligence();
        ItemStack item = null;
        Material material = RPGI.getMaterial();
        short subid = (short)((RPGI.getSubmaterial() != 0) ? RPGI.getSubmaterial() : 0);
        item = new ItemStack(material, 1, subid);
        List<String> lore = new ArrayList<>();

        ItemMeta meta = item.getItemMeta();
        meta.removeAttributeModifier(Attribute.ATTACK_SPEED);
        AttributeModifier speedModifier = new AttributeModifier(
                new NamespacedKey(Aeternum.getInstance(), "attack_speed"),
                100.0,
                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND
        );
        meta.addAttributeModifier(Attribute.ATTACK_SPEED, speedModifier);
        meta.setDisplayName(name);

        if (enchant != 0)
            meta.setDisplayName(name + " §7[§c+" + enchant + "§7]");

        lore.add("");
        addStatIfNonZero(lore, " §4⚔ §7Скорость атаки: " + attackSpeed, attackSpeed > 0);
        addStatIfNonZero(lore, " §4⚔ §7Урон: " + damage + "-" + maxdamage, damage > 0);
        addStatIfNonZero(lore, " §49 §7Мощь: " + attack + "-" + maxattack, attack > 0);
        addStatIfNonZero(lore, " §6☤ §7Шанс крит. удара: " + critchance + "%", critchance > 0);
        addStatIfNonZero(lore, " §cψ §7Вампиризм: " + vampiric + "%", vampiric > 0);
        addStatIfNonZero(lore, " §cψ §7Подавление Концентрации: " + focusburn, focusburn > 0);
        addStatIfNonZero(lore, " §7⛨ §7Здоровье: " + health, health > 0);
        addStatIfNonZero(lore, " §7⛨ §7Защита: " + armor, armor > 0);
        addStatIfNonZero(lore, " §6❂ §7Щит: " + shield, shield > 0);
        //addStatIfNonZero(lore, " §2⚸ §7Восстановление: " + trueregeneration , trueregeneration > 0);
        //addStatIfNonZero(lore, " §2⚸ §7Ренерация концентрации: " + trueregeneration , trueregeneration > 0);
        addStatIfNonZero(lore, " §2⟿ §7Уклонение: " + dodge + "%", dodge > 0);
        addStatIfNonZero(lore, " §2⚸ §7Боевая регенерация: " + trueregeneration , trueregeneration > 0);
        addStatIfNonZero(lore, " §4⚔ §7Доп. урон: " + dopDamage + "%", dopDamage > 0);
        addStatIfNonZero(lore, " §b⚔ §7Скорость: " + speed + "%", speed > 0);

        if(agility != 0 || strength != 0 || intelligence != 0){
            lore.add("");
            lore.add("§7Атрибуты:");
            addStatIfNonZero(lore, "§7Сила: " + strength, strength > 0);
            addStatIfNonZero(lore, "§7Ловкость: " + agility, agility > 0);
            addStatIfNonZero(lore, "§7Интеллект: " + intelligence, intelligence > 0);
            addStatIfNonZero(lore, "§7Удача: " + intelligence, intelligence > 0);
            lore.add("");
        }
        addStatIfNonZero(lore, "§7Требуемый уровень: " + level, level > 0);
        if(p != null && level > 0){
            if(p.getLevel() >= level){
                lore.add("§2Требуемый уровень: " + level + " §a✔");
            }else {
                lore.add("§cТребуемый уровень: " + level + " §c✖");
            }
        }

        if(RPGI.getLore() != null){
            lore.add("§6---------------");
            String[] loreItem = RPGI.getLore().split(";");
            lore.addAll(Arrays.asList(loreItem).subList(0, loreItem.length));
        }
        addStatIfNonZero(lore, "§7Цена предмета: " + getPrice(itemprice, enchant), itemprice > 0);

        if (soulbound == 1)
            lore.add("§4Привязано к персонажу");
        if (soulbound == 2)
            lore.add("§4Квестовый предмет");

        lore.add(getQuality(quality));

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(getItemStat.keys.get("id"), PersistentDataType.INTEGER, id);
        pdc.set(getItemStat.keys.get("type"), PersistentDataType.INTEGER, type);
        switch (type){

            case 2 -> {
                pdc.set(getItemStat.keys.get("enchant"), PersistentDataType.INTEGER, enchant);
                if(attackSpeed != 0)
                    pdc.set(getItemStat.keys.get("attackspeed"), PersistentDataType.DOUBLE, attackSpeed);
                pdc.set(getItemStat.keys.get("damage"), PersistentDataType.INTEGER, damage);
                pdc.set(getItemStat.keys.get("maxdamage"), PersistentDataType.INTEGER, maxdamage);
                pdc.set(getItemStat.keys.get("attack"), PersistentDataType.INTEGER, attack);
                pdc.set(getItemStat.keys.get("maxattack"), PersistentDataType.INTEGER, maxattack);
                pdc.set(getItemStat.keys.get("critchance"), PersistentDataType.INTEGER, critchance);
                pdc.set(getItemStat.keys.get("vampiric"), PersistentDataType.INTEGER, vampiric);
                pdc.set(getItemStat.keys.get("ignorarmor"), PersistentDataType.INTEGER, ignorarmor);
                pdc.set(getItemStat.keys.get("itemprice"), PersistentDataType.INTEGER, itemprice);
                pdc.set(getItemStat.keys.get("scalestrength"), PersistentDataType.INTEGER, scaleAtStrength);
                pdc.set(getItemStat.keys.get("scaleagility"), PersistentDataType.INTEGER, scaleAtAgility);
                pdc.set(getItemStat.keys.get("scaleintelligence"), PersistentDataType.INTEGER, scaleAtIntelligence);
                pdc.set(getItemStat.keys.get("focusburn"), PersistentDataType.INTEGER, focusburn);
            }
            case 3 -> {
                pdc.set(getItemStat.keys.get("enchant"), PersistentDataType.INTEGER, enchant);
                pdc.set(getItemStat.keys.get("health"), PersistentDataType.INTEGER, health);
                pdc.set(getItemStat.keys.get("regen"), PersistentDataType.INTEGER, trueregeneration);
                pdc.set(getItemStat.keys.get("armor"), PersistentDataType.INTEGER, armor);
                pdc.set(getItemStat.keys.get("shield"), PersistentDataType.INTEGER, shield);
                pdc.set(getItemStat.keys.get("itemprice"), PersistentDataType.INTEGER, itemprice);
                pdc.set(getItemStat.keys.get("strength"), PersistentDataType.INTEGER, strength);
                pdc.set(getItemStat.keys.get("agility"), PersistentDataType.INTEGER, agility);
                pdc.set(getItemStat.keys.get("intelligence"), PersistentDataType.INTEGER, intelligence);

            }
            case 4 -> {

            }

        }
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.setLore(lore);
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        item.setAmount(count);
        return item;
    }

    public String getPrice(int itemprice, int enchant) {
        itemprice += (int)Math.max(0.0D, itemprice * 0.5D * enchant);
        String price = "";
        int emerald5 = 0;
        int emerald4 = 0;
        int emerald3 = 0;
        int emerald2 = 0;
        int emerald1 = 0;
        while (itemprice >= 16777216) {
            itemprice -= 16777216;
            emerald5++;
        }
        while (itemprice >= 262144) {
            itemprice -= 262144;
            emerald4++;
        }
        while (itemprice >= 4096) {
            itemprice -= 4096;
            emerald3++;
        }
        while (itemprice >= 64) {
            itemprice -= 64;
            emerald2++;
        }
        while (itemprice > 0 && itemprice < 64) {
            itemprice--;
            emerald1++;
        }
        if (emerald5 > 0)
            price = price + "§7" + emerald5 + " §6⛃ ";
        if (emerald4 > 0)
            price = price + "§7" + emerald4 + " §5⛃ ";
        if (emerald3 > 0)
            price = price + "§7" + emerald3 + " §9⛃ ";
        if (emerald2 > 0)
            price = price + "§7" + emerald2 + " §2⛃ ";
        if (emerald1 > 0)
            price = price + "§7" + emerald1 + " §f⛃ ";
        return price;
    }


    public String getQuality(int quality) {
        if (quality == 1)
            return "§8§nПосредственный предмет";
        if (quality == 2)
            return "§2§nКачественный предмет";
        if (quality == 3)
            return "§9§nОтменный предмет";
        if (quality == 4)
            return "§5§nДревний предмет";
        if (quality == 5)
            return "§6§nМифический предмет";
        if (quality == 6)
            return "§e§nАртефакт";
        if (quality == 7)
            return "§4§nБожественный предмет";
        if (quality == 11)
            return "§4§lСлужебный предмет";
        return "";
    }

    private String getScale(int value) {
        String[] grades = { "E", "§2D", "§9C", "§5B", "§6A", "§4S" };
        return (value <= grades.length && value > 0) ? grades[value - 1] : "";
    }

    private void addStatIfNonZero(List<String> lore, String text, boolean condition) {
        if (condition) {
            lore.add(text);
        }
    }
}
