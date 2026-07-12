package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.spells.enums.iceEffect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.SQLException;
import java.util.Objects;

public class waterProjectileRune
{
    public static void defaultExplosionFrailtySlowRunes(Player caster, Location location, LivingEntity entity) throws SQLException {
    // frailty - обычная руна, увеличивает физ урон на 10 секунд.
        // explosion - редкая руна, эффект работает в область.
        // default - понижает скорость атаки в 1.5 раза.
        // fastrune скорость 2 раза выше, урон и перезарядка в 2 раза ниже, эффект так-же снижен в 2 раза
        // slow - обыная руна, убирает скорость передвижения на 3 секунды.
        playerInfo player = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = player.getActiveRunes().get(ElementSpellsSelection.Spells.ICEBALL);
        switch(rune){
            case "fastcast" -> MobManager.damageMob(entity, 5, caster, false);
            case "default" -> applyFreezeEffect(entity, 200, caster);
            case "explosion" -> {
                for(Entity ent : entity.getNearbyEntities(5,5,5)){
                    if (ent != caster && ent instanceof LivingEntity livingEnt) applyFreezeEffect(livingEnt, 200, caster);
                }
            }
            case "frailty" -> MobManager.damageMob(entity, 12, caster, false);
            case "slow" -> {
                double originalSpeed = Objects.requireNonNull(entity.getAttribute(Attribute.MOVEMENT_SPEED)).getValue();
                entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
                Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                    if (entity.isValid()) {
                        entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(originalSpeed);
                    }
                }, 20L * 3);
            }
        }

    }


    public static void applyFreezeEffect(LivingEntity entity, int durationTicks, Player caster) {
        World world = entity.getWorld();
        Location loc = entity.getLocation();

        ActiveMob mob = MobManager.getActiveMobs().get(entity.getUniqueId());
        mob.setAttackSpeed(mob.getAttackSpeed() * 2);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= durationTicks || entity.isDead()) {
                    mob.setAttackSpeed(mob.getAttackSpeed() / 2);
                    iceEffect.spawnThawEffect(entity.getLocation(), caster);
                    this.cancel();
                    return;
                }

                iceEffect.spawnFreezeParticles(entity.getLocation(), caster);

                if (ticks % 30 == 0) {
                    caster.playSound(entity.getLocation(), Sound.BLOCK_GLASS_HIT, 0.2f, 0.8f);
                }

                ticks += 5;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 5L);
    }
}
