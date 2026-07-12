package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;


public class earthProjectileRune {

    public static void defaultHeavyBlowRunes(Player caster, Location location, LivingEntity entity) {

        playerInfo player = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = player.getActiveRunes().get(ElementSpellsSelection.Spells.EARTHBALL);
        switch (rune){
            case "heavyBlow" -> MobManager.setStan(entity, 2);
            case "reducedArmor" -> {
                ActiveMob mob = MobManager.getActiveMobs().get(entity.getUniqueId());
                int armor = mob.getCurrentArmor();
                mob.setCurrentArmor((int) (mob.getCurrentArmor() - Math.round(mob.getCurrentArmor() * 0.1)));
                Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> mob.setCurrentArmor(armor), 200L);
            }

        }
        // heavy blow - стан на 2 секунды.
        // default - есть ниже.
        // fastrune скорость 2 раза выше, урон и перезарядка в 2 раза ниже. эффект так-же снижен в 2 раза
        // magnetizm - редкая руна, увеличивает толкание моба до 3 раз и так-же наносит урон за каждый толчок.
        // уменьшение брони - обычная руна, уменьшает броню цели.

    }

    public static void defaultRune(Player caster, Location loc, Set<UUID> entityList, String rune) {
        double radius = rune.equals("magnetizm") ? 4.0 : 2.0;

        for (Entity entity : loc.getNearbyEntities(radius, radius, radius)) {
            UUID entityId = entity.getUniqueId();

            if (entity instanceof LivingEntity && entity != caster && !entityList.contains(entityId)) {
                entityList.add(entityId);

                // Первое притяжение к снаряду
                applyMagnetEffect(entity, loc, 0.5);

                if (rune.equals("magnetizm")) {
                    // Запускаем серию притяжений одним таском
                    new BukkitRunnable() {
                        private int pullCount = 0;

                        @Override
                        public void run() {
                            // 2 дополнительных притяжения
                            if (!entity.isValid() || pullCount >= 2) {
                                this.cancel();
                                return;
                            }

                            pullCount++;
                            applyMagnetEffect(entity, caster.getLocation(), 0.4 - (pullCount * 0.1));
                        }
                    }.runTaskTimer(Aeternum.getInstance(), 8L, 8L);
                }
            }
        }
    }

    private static void applyMagnetEffect(Entity entity, Location target, double baseStrength) {
        Location entityLoc = entity.getLocation();
        Vector direction = target.toVector().subtract(entityLoc.toVector()).normalize();
        double distance = entityLoc.distance(target);
        double strength = baseStrength / (distance + 0.1);

        Vector force = direction.multiply(strength);
        force.setY(force.getY() + 0.1);
        entity.setVelocity(force);
    }
}
