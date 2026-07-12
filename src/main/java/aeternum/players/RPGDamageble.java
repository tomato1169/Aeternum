package aeternum.players;

import aeternum.Aeternum;
import aeternum.Events.EventsCore;
import aeternum.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataType;

public class RPGDamageble {
    public int health;

    public int maxhealth;


    public static void damage(Entity entity, int damage, String type, String damagerName) {

        if (entity == null || damage < 0) {
            return;
        }


        if (!(entity instanceof Player player)) {
            return;
        }

        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        if (playerInfo == null) {
            return;
        }

        int newHealth = Math.max(playerInfo.getHealth() - damage, 0);

        setHealth(player, newHealth, damagerName);

        //playerInfo.getBuff().put("DAMAGE_COOLDOWN", System.currentTimeMillis() + 9000L);

        if (damage > 0.0D) {
            handleDamageEffects(player, playerInfo, damage);
        }
    }

    private static void handleDamageEffects(Player player, playerInfo playerInfo, int damage) {
        /*
        if (rpgPlayer.isDamageNotificationsEnabled()) {
            player.sendMessage(String.format("Получено урона: %.1f", damage));
        } */


        EventsCore.unmount(player);


        WorldUtils.damageParticle(player.getLocation());


        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);
    }

    public static void setMana(Entity entity, int amount) {
        Player player = Bukkit.getPlayer(entity.getName());

        playerInfo p = PlayerManager.getInstance().getPlayer(player.getName());
        if (p == null)
            return;
        p.setFocus(amount);
    }

    public static void setHealth(Entity entity, int amount, String damagerName) {

        if (!(entity instanceof Player player) || !player.isValid()) {
            return;
        }

        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        if (playerInfo == null) {
            return;
        }

        /*
        if (amount <= 0.0D) {
            handleDeath(player, damageType, damagerName);
            return;
        } */

        int maxHealth = playerInfo.getMaxHealth();
        int newHealth = Math.min(amount, maxHealth);


        setHealthMetadata(player, newHealth);

        updateVisualHealth(player, playerInfo, newHealth, maxHealth);
    }

    private static void setHealthMetadata(Player player, int health) {
       PlayerManager.getInstance().getPlayer(player.getName()).setHealth(health);
    }
    private static void updateVisualHealth(Player player, playerInfo playerInfo,
                                           double currentHealth, double maxHealth) {
        double healthPercent = (currentHealth / maxHealth) * 100.0;
        double displayHealth = Math.max(
                1.0D,
                0.2D * healthPercent
        );
        player.setHealth(displayHealth);
    }

}
