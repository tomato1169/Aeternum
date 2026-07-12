package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import aeternum.spells.MagicProjectile;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class darkEffect {

    public static void createDarkballTrail(Location loc, Player p) {
        p.spawnParticle(Particle.SQUID_INK, loc, 4, 0.3, 0.3, 0.3, 0.02);
        p.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, loc, 3, 0.4, 0.4, 0.4, 0.015);

        if (Math.random() < 0.25) {
            p.spawnParticle(Particle.REVERSE_PORTAL, loc, 2, 0.2, 0.2, 0.2, 0.01);
            p.spawnParticle(Particle.WITCH, loc, 1, 0.3, 0.3, 0.3, 0.008);
        }

        p.spawnParticle(Particle.ASH, loc, 2, 0.2, 0.2, 0.2, 0.005);

        double time = System.currentTimeMillis() * 0.008;
        for (int i = 0; i < 2; i++) {
            double angle = time + (i * Math.PI);
            double x = Math.cos(angle) * 0.6;
            double z = Math.sin(angle) * 0.6;
            p.spawnParticle(Particle.LARGE_SMOKE, loc.clone().add(x, 0, z), 1, 0, 0, 0, 0.003);
        }

        if (Math.random() < 0.04) {
            p.playSound(loc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.3f, 1.8f);
        }
    }

    public static void createDarknessAreaEffect(Player caster, String rune) {
        final Location center = caster.getLocation();
        final World world = center.getWorld();
        final double radius = 6.0;
        final int duration = 10 * 20; // 8 секунд

        Particle.DustOptions darkPurpleDust = MagicProjectile.getColor(50,0,80, 1.2f);

        Particle.DustOptions  blackDust = MagicProjectile.getColor(10,10,10, 1.0f);


        new BukkitRunnable() {
            int ticks = 0;
            final Map<LivingEntity, Integer> grabbedEntities = new HashMap<>();

            @Override
            public void run() {
                if (ticks >= duration) {
                    for (int i = 0; i < 12; i++) {
                        double angle = 2 * Math.PI * i / 12;
                        double x = Math.cos(angle) * radius;
                        double z = Math.sin(angle) * radius;
                        Location particleLoc = center.clone().add(x, 0, z);
                        caster.spawnParticle(Particle.LARGE_SMOKE, particleLoc, 5, 0.5, 1, 0.5, 0.1);
                    }
                    caster.playSound(center, Sound.ENTITY_WARDEN_DIG, 0.6f, 0.5f);
                    this.cancel();
                    return;
                }

                if (ticks % 10 == 0) {
                    spawnRandomTentacle(world, center, caster, radius, darkPurpleDust, blackDust);
                }

                if (ticks % 20 == 0) {
                    for (Entity entity : center.getNearbyEntities(radius, 3, radius)) {
                        if (entity instanceof LivingEntity livingEntity && !(entity instanceof Player)) {

                            double grabChance = 0.6 - (MobManager.getActiveMobs().get(entity.getUniqueId()).getGlitch() * 2);

                            if (Math.random() < grabChance && !grabbedEntities.containsKey(livingEntity)) {
                                grabbedEntities.put(livingEntity, 0);
                                startTentacleGrab(caster, livingEntity, darkPurpleDust);
                            }
                        }
                    }
                }

                grabbedEntities.entrySet().removeIf(entry -> {
                    LivingEntity entity = entry.getKey();
                    int grabTime = entry.getValue();

                    if (!entity.isValid() || entity.getLocation().distance(center) > radius + 2) {

                        caster.spawnParticle(Particle.WHITE_SMOKE, entity.getLocation(), 10, 0.3, 1, 0.3, 0.05);
                        return true;
                    }


                    if (ticks % 5 == 0) {

                        for (int i = 0; i < 8; i++) {
                            double angle = 2 * Math.PI * i / 8;
                            double offset = 0.8;
                            double x = Math.cos(angle) * offset;
                            double z = Math.sin(angle) * offset;
                            Location particleLoc = entity.getLocation().add(x, 0.5, z);
                            caster.spawnParticle(Particle.DUST, particleLoc, 1, 0, 0, 0, 0, darkPurpleDust);
                        }


                        for (double y = 0; y <= 1.5; y += 0.3) {
                            Location threadLoc = entity.getLocation().add(0, y, 0);
                            caster.spawnParticle(Particle.REVERSE_PORTAL, threadLoc, 1, 0.1, 0.1, 0.1, 0);
                        }

                        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 2));
                        entity.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 40, 1));

                        if (grabTime % 40 == 0) {
                                MobManager.damageMob(entity, 3, caster, false);
                        }
                    }

                    entry.setValue(grabTime + 1);
                    return false;
                });

                if (ticks % 5 == 0) {
                    for (int i = 0; i < 4; i++) {
                        double angle = Math.random() * 2 * Math.PI;
                        double distance = Math.random() * radius;
                        double x = Math.cos(angle) * distance;
                        double z = Math.sin(angle) * distance;
                        Location auraLoc = center.clone().add(x, 0.2, z);
                        caster.spawnParticle(Particle.SMOKE, auraLoc, 2, 0.3, 0.1, 0.3, 0.02);
                    }
                }

                if (ticks % 40 == 0) {
                    caster.playSound(center, Sound.ENTITY_WARDEN_HEARTBEAT, 0.4f, 0.3f);
                }

                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
    }

    private static void spawnRandomTentacle(World world, Location center, Player p, double radius,
                                            Particle.DustOptions darkPurple, Particle.DustOptions black) {
        double angle = Math.random() * 2 * Math.PI;
        double distance = Math.random() * radius;
        double x = Math.cos(angle) * distance;
        double z = Math.sin(angle) * distance;
        Location tentacleBase = center.clone().add(x, 0, z);

        new BukkitRunnable() {
            double height = 0;

            @Override
            public void run() {
                if (height > 2.5) {
                    this.cancel();
                    return;
                }

                for (double y = 0; y <= height; y += 0.2) {
                    Location segmentLoc = tentacleBase.clone().add(0, y, 0);

                    double swirl = Math.sin(y * 2 + System.currentTimeMillis() * 0.01) * 0.2;
                    segmentLoc.add(swirl, 0, swirl);

                   p.spawnParticle(Particle.DUST, segmentLoc, 1, 0.05, 0.05, 0.05, 0, darkPurple);

                    if (y % 0.5 < 0.1) {
                        for (int i = 0; i < 3; i++) {
                            double spikeAngle = 2 * Math.PI * i / 3;
                            double spikeX = Math.cos(spikeAngle) * 0.15;
                            double spikeZ = Math.sin(spikeAngle) * 0.15;
                            Location spikeLoc = segmentLoc.clone().add(spikeX, 0, spikeZ);
                            p.spawnParticle(Particle.DUST, spikeLoc, 1, 0, 0, 0, 0, black);
                        }
                    }
                }

                if (height < 0.5) {
                    p.spawnParticle(Particle.LARGE_SMOKE, tentacleBase, 3, 0.2, 0.1, 0.2, 0.05);
                }

                height += 0.3;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }

    private static void startTentacleGrab(Player p, LivingEntity entity, Particle.DustOptions darkPurple) {
        new BukkitRunnable() {
            int grabTicks = 0;

            @Override
            public void run() {
                if (grabTicks >= 20 || !entity.isValid()) {
                    this.cancel();
                    return;
                }

                p.spawnParticle(Particle.SQUID_INK, entity.getLocation().add(0, 1, 0), 8, 0.4, 0.6, 0.4, 0.1);
                p.spawnParticle(Particle.DUST, entity.getLocation(), 5, 0.3, 0.5, 0.3, 0, darkPurple);

                if (grabTicks == 0) {
                    p.playSound(entity.getLocation(), Sound.ENTITY_WARDEN_DIG, 0.5f, 0.6f);
                }

                grabTicks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
    }
}
