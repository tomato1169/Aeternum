package aeternum.players;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.items.RPGItemContainer;
import aeternum.items.getItemStat;
import aeternum.mobs.ActiveMob;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import static aeternum.players.DamageSystemPVEPlayer.getStat;

public class DamageSystemPVP implements Listener {

    @EventHandler
    public void playerByPlayer(EntityDamageByEntityEvent e) {

        if (!(e.getEntity() instanceof Player victim)) return;
        if (!(e.getDamager() instanceof Player) && !(e.getDamager() instanceof Arrow)) return;

        playerInfo victimRPG = PlayerManager.getInstance().getPlayer(victim.getName());
        if (victimRPG == null) return;

        Player damager = null;
        double damagePower = 1.0;
        ItemStack weapon = null;

        if (e.getDamager() instanceof Arrow arrow) {
            PersistentDataContainer pdc = arrow.getPersistentDataContainer();

            if (!pdc.has(new NamespacedKey(Aeternum.getInstance(), "caster"), PersistentDataType.STRING)) return;

            String casterUuid = pdc.get(new NamespacedKey(Aeternum.getInstance(), "caster"), PersistentDataType.STRING);
            double length = pdc.getOrDefault(
                    new NamespacedKey(Aeternum.getInstance(), "length"),
                    PersistentDataType.DOUBLE,
                    1.0
            );

            assert casterUuid != null;
            damager = (Player) Bukkit.getPlayer(casterUuid);
            damagePower = Math.max(1.0, length / 1.5);
            weapon = bytesToItemStack(
                    pdc.get(new NamespacedKey(Aeternum.getInstance(), "item"), PersistentDataType.BYTE_ARRAY)
            );
        } else {
            damager = (Player) e.getDamager();
            weapon = damager.getInventory().getItemInMainHand();
        }
        assert damager != null;
        playerInfo damagerRPG = PlayerManager.getInstance().getPlayer(damager.getName());
        if (damagerRPG == null ||
                victimRPG.isSavezone() ||
                damagerRPG.isSavezone() ||
                victim.equals(damager)) {
            return;
        }


       /* if (damagerRPG.getLevel() < 15 || victimRPG.getLevel() < 15) {
            damager.sendMessage(WorldUtils.worldName() + " Требуется 15+ уровень!");
            return;
        }

        if (Math.abs(damagerRPG.getLevel() - victimRPG.getLevel()) > 3) {
            damager.sendMessage(WorldUtils.worldName() + " Разница уровней > 3!");
            return;
        }


        if (damagerRPG.getParty() != null &&
                damagerRPG.getParty().containsKey(victim.getName())) {
            return;
        }

        */


        int weaponId = DamageSystemPVEPlayer.getStat(weapon, "id");

        int enchant = DamageSystemPVEPlayer.getStat(weapon, "enchant");

        int minDamage = DamageSystemPVEPlayer.getStat(weapon, "damage");
        int maxDamage = DamageSystemPVEPlayer.getStat(weapon, "maxdamage");
        int minAttack = DamageSystemPVEPlayer.getStat(weapon, "attack");
        int maxAttack = DamageSystemPVEPlayer.getStat(weapon, "maxattack");
        int critChance = DamageSystemPVEPlayer.getStat(weapon, "critchance");
        int vampiricProcent = DamageSystemPVEPlayer.getStat(weapon, "vampiric");
        int ignoringArmor = DamageSystemPVEPlayer.getStat(weapon, "ignorarmor");

        int finalDamage = calculateFinalDamage(
                minDamage, maxDamage, minAttack, maxAttack,
                critChance,
                ignoringArmor, damagerRPG, victimRPG
        );
        double vampiricTotal = ((vampiricProcent > 0.0D) ? (finalDamage * vampiricProcent / 100.0D) : 0.0D);


        ActionBar.actionbar(damager, 1, "§a(§l+" + Math.round(vampiricTotal) + "§a) §c❤ §c§l" + damagerRPG.getHealth() + "§7§l/§cl " + damagerRPG.getMaxHealth() + "§8||| §c❤ §c§l" + victimRPG.getHealth() + "§7§l/§c§l" + victimRPG.getMaxHealth() + " §c(§l-" + finalDamage + "§c)");

    }

    private int calculateFinalDamage(int minDamage, int maxDamage, int minAttack, int maxAttack,
                                     int critChance, int ignoringArmor,
                                     playerInfo damager, playerInfo victim) {
        int finaldamage = 0;
        int damage = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
        int attack = ThreadLocalRandom.current().nextInt(minAttack, maxAttack + 1);
        double mitigation = (double) victim.getArmor() / (victim.getArmor() + victim.getShield() + 50);
        finaldamage = (int) Math.round((damage + attack) * (1 - mitigation));
        if( ThreadLocalRandom.current().nextInt(100) <= critChance) finaldamage *= 2;
        return finaldamage;
    }


    private byte[] itemStackToBytes(ItemStack item) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
        dataOutput.writeObject(item);
        return outputStream.toByteArray();
    }

    private ItemStack bytesToItemStack(byte[] data) {
        try {
            return (ItemStack) new BukkitObjectInputStream(
                    new ByteArrayInputStream(data)
            ).readObject();
        } catch (IOException | ClassNotFoundException e) {
            return null;
        }
    }

}
