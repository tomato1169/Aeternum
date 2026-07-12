package aeternum.mobs;

import aeternum.WorldUtils;
import aeternum.players.PlayerManager;
import aeternum.players.RPGDamageble;
import aeternum.players.playerInfo;
import com.comphenix.protocol.PacketType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.sql.SQLException;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class DamageSystemMob implements Listener {

    private final Random random = new Random();


    @EventHandler
    public void onMobDamagePlayer(EntityDamageByEntityEvent e) {

        Entity mob = getAttackingEntity(e.getDamager());
        if (mob == null) {
            return;
        }

        ActiveMob mobInfo = MobManager.getActiveMobs().get(mob.getUniqueId());
        if (mobInfo == null) {
            return;
        }

        Entity victim = e.getEntity();

        ActiveMob victimMob = MobManager.getActiveMobs().get(victim.getUniqueId());
        if (victimMob != null) {
            handleMobVsMob(mobInfo, victimMob, e);
            return;
        }

        if (victim instanceof Player player) {
            if (e.getDamager() instanceof Player) {
                return;
            }
            playerInfo playerinfo = PlayerManager.getInstance().getPlayer(player.getName());
            if (playerinfo == null) {
                return;
            }

            e.setCancelled(true);
            int finalDamage = calculateFinalDamage(playerinfo, mobInfo);
            applyEffects(player, playerinfo, mob, mobInfo, finalDamage);
            return;
        }
    }

    private Entity getAttackingEntity(Entity damager) {
        if (damager instanceof Projectile projectile) {

            if (damager.hasMetadata("caster")) {
                return null;
            }
            return (Entity) projectile.getShooter();
        }
        return damager;
    }

    private void handleMobVsMob(ActiveMob attacker, ActiveMob victim, EntityDamageByEntityEvent e) {
        e.setCancelled(true);

        int damage = calculateMobDamage(attacker, victim);
        boolean isBow = attacker.getTemplate().getType().equals("bower");

        MobManager.damageMob(victim.getEntity(), damage, attacker.getEntity(), isBow);

    }

    private int calculateMobDamage(ActiveMob attacker, ActiveMob victim) {
        return attacker.getCurrentAttack(); // Пример
    }

    private int calculateFinalDamage(playerInfo victim, ActiveMob activeMob) {
        int finaldamage = 0;
        int damage = activeMob.getCurrentAttack();
        double mitigation = (double) victim.getArmor() / (victim.getArmor() + victim.getShield() + 50);
        finaldamage = (int) Math.round((damage) * (1 - mitigation));
        if( ThreadLocalRandom.current().nextInt(100) <= activeMob.getCritchance()) finaldamage *= 2;
        return finaldamage;
    }

    private void applyEffects(Player player, playerInfo playerinfo, Entity mob, ActiveMob activemob, int damage) {

        RPGDamageble.damage(player, damage, null, null);
        player.damage(0.1);
        playerinfo.getDebuff().put("ctMob", System.currentTimeMillis() + 4000L);

        if (activemob.getVampiric() > 0 && mob instanceof LivingEntity livingMob) {
            int healAmount = damage * activemob.getVampiric() / 100;
            MobManager.addHealth(livingMob, healAmount);
        }

        player.setMaximumNoDamageTicks(0);
        player.setNoDamageTicks(0);


        WorldUtils.damageParticle(player.getLocation());

        // ScriptsCheck.ScriptsOnAttack(mob, player, damage);
    }

}
