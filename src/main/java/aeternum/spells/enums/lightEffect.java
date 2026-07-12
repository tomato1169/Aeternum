package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import aeternum.spells.MagicProjectile;
import aeternum.spells.runesPacket.lightAreaRunes;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class lightEffect {

    public static void createLightballTrail(Location loc, Player p) {

        p.spawnParticle(Particle.GLOW, loc, 5, 0.3, 0.3, 0.3, 0.02);
        p.spawnParticle(Particle.END_ROD, loc, 3, 0.4, 0.4, 0.4, 0.015);

        if (Math.random() < 0.2) {
            p.spawnParticle(Particle.FIREWORK, loc, 2, 0.2, 0.2, 0.2, 0.01);
            p.spawnParticle(Particle.GLOW_SQUID_INK, loc, 1, 0.3, 0.3, 0.3, 0.008);
        }
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(i * 90);
            double x = Math.cos(angle) * 0.5;
            double z = Math.sin(angle) * 0.5;
            p.spawnParticle(Particle.ELECTRIC_SPARK, loc.clone().add(x, 0, z), 1, 0, 0, 0, 0.004);
        }

        if (Math.random() < 0.05) {
            p.playSound(loc, Sound.BLOCK_BELL_USE, 0.2f, 2.0f);
            p.playSound(loc, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.3f, 1.5f);
        }
    }


    public static void createLightSphereEffect(Player caster, String rune) {
        Location center = caster.getLocation();
        final Location sphereCenter = center.clone().add(0, 3, 0);
        final double maxRadius = 10.0;
        final int totalWaves = 7;
        final int PARTICLE_RENDER_INTERVAL = 5;

        Particle.DustOptions lightPinkDust = MagicProjectile.getColor(255,182,193, 1.0f);
        Particle.DustOptions hotPinkDust = MagicProjectile.getColor(255,105,180, 0.8f);

        final boolean[] isActive = {true};

        final double[] currentPulse = {0.6};
        final boolean[] isPulsingOut = {true};

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!isActive[0] || ticks >= 300) {
                    this.cancel();
                    return;
                }

                if (ticks % 40 == 0 && ticks > 0) {
                    isPulsingOut[0] = true;
                    currentPulse[0] = 0.6;
                }

                if (isPulsingOut[0]) {
                    currentPulse[0] += 0.025;
                    if (currentPulse[0] >= 1.2) {
                        isPulsingOut[0] = false;
                    }
                } else {
                    currentPulse[0] -= 0.012;
                    if (currentPulse[0] <= 0.6) {
                        currentPulse[0] = 0.6;
                    }
                }

                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L); // ← КАЖДЫЙ ТИК

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!isActive[0] || ticks >= 300) {
                    this.cancel();
                    for (int i = 0; i < 12; i++) {
                        caster.spawnParticle(Particle.HEART, sphereCenter, 2, 0.3, 0.3, 0.3, 0);
                    }
                    caster.playSound(sphereCenter, Sound.BLOCK_BEACON_DEACTIVATE, 0.5f, 1.5f);
                    return;
                }

                double pulse = currentPulse[0];

                for (int i = 0; i < 14; i++) {
                    double horizontalAngle = 2 * Math.PI * i / 14;
                    for (int j = 0; j < 6; j++) {
                        double verticalAngle = Math.PI * j / 6;
                        double x = Math.cos(horizontalAngle) * Math.sin(verticalAngle) * pulse;
                        double z = Math.sin(horizontalAngle) * Math.sin(verticalAngle) * pulse;
                        double y = Math.cos(verticalAngle) * pulse;
                        Location particleLoc = sphereCenter.clone().add(x, y, z);

                        if (j % 2 == 0) {
                            caster.spawnParticle(Particle.DUST, particleLoc, 1, 0, 0, 0, 0, lightPinkDust);
                        } else {
                            caster.spawnParticle(Particle.DUST, particleLoc, 1, 0, 0, 0, 0, hotPinkDust);
                        }
                    }
                }

                double ringRotation = ticks * 0.1;
                for (int ring = 0; ring < 2; ring++) {
                    double ringOffset = ring * Math.PI * 2 / 2;
                    for (int i = 0; i < 10; i++) {
                        double angle = 2 * Math.PI * i / 10 + ringRotation + ringOffset;
                        double ringRadius = pulse * 1.2;
                        double x = Math.cos(angle) * ringRadius;
                        double z = Math.sin(angle) * ringRadius;
                        Location ringLoc = sphereCenter.clone().add(x, 0, z);
                        caster.spawnParticle(Particle.DUST, ringLoc, 1, 0, 0, 0, 0, hotPinkDust);
                    }
                }

                if (Math.abs(pulse - 1.2) < 0.05) {
                    caster.spawnParticle(Particle.HEART, sphereCenter, 3, 0.3, 0.3, 0.3, 0);
                    caster.playSound(sphereCenter, Sound.BLOCK_BELL_USE, 0.15f, 1.8f);
                }

                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, PARTICLE_RENDER_INTERVAL); // ← РЕДКО

        for (int i = 0; i < totalWaves; i++) {
            final boolean isLastWave = (i == totalWaves - 1);
            long delay = i == 0 ? 20L : 20L + (i * 40L);
            new BukkitRunnable() {
                @Override
                public void run() {
                    createLightWave(center, maxRadius, caster, isLastWave, isActive);
                }
            }.runTaskLater(Aeternum.getInstance(), delay);
        }
    }

    private static void createLightWave(Location groundCenter, double maxRadius, Player caster,
                                        boolean isLastWave, boolean[] isActive) {
        final double[] radius = {0.1};
        final double waveHeight = 1.0;
        final double speed = 0.6;
        final int PARTICLE_RENDER_INTERVAL = 2;
        final int DAMAGE_CHECK_INTERVAL = 4;
        final Set<UUID> damagedMobs = new HashSet<>();

        Particle.DustOptions orangeDust = MagicProjectile.getColor(255,165,0, 1.5f);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (radius[0] > maxRadius) {
                    this.cancel();
                    if (isLastWave) {
                        isActive[0] = false;
                    }
                    return;
                }
                for (LivingEntity entity : groundCenter.getWorld().getLivingEntities()) {
                    // Проверка дистанции (быстрая)
                    if (entity.getLocation().distanceSquared(groundCenter) > (maxRadius + 3) * (maxRadius + 3)) {
                        continue;
                    }

                    // Проверяем, что моб на высоте волны
                    double entityY = entity.getLocation().getY();
                    double waveY = groundCenter.getY() + waveHeight;
                    if (Math.abs(entityY - waveY) > 1.2) continue;

                    // Горизонтальная дистанция от центра
                    double dx = entity.getLocation().getX() - groundCenter.getX();
                    double dz = entity.getLocation().getZ() - groundCenter.getZ();
                    double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

                    // Волна коснулась моба? (с допуском 0.5 блока)
                    if (Math.abs(horizontalDistance - radius[0]) < 0.5) {
                        UUID entityId = entity.getUniqueId();

                        // Если уже нанесли урон этому мобу на этой волне — пропускаем
                        if (damagedMobs.contains(entityId)) continue;
                        damagedMobs.add(entityId);

                        if (entity == caster || !entity.isValid()) continue;

                        // Эффекты попадания (только визуал, не влияет на геймплей)
                        caster.spawnParticle(Particle.GLOW, entity.getLocation().clone().add(0, 1, 0), 8, 0.4, 0.6, 0.4, 0.03);
                        caster.spawnParticle(Particle.DUST, entity.getLocation(), 5, 0.3, 0.5, 0.3, 0, orangeDust);

                        // Отброс от центра
                        Vector knockback = entity.getLocation().toVector().subtract(groundCenter.toVector());
                        knockback.setY(0.3);
                        knockback.normalize();
                        knockback.multiply(1.2);
                        entity.setVelocity(knockback);

                        // Урон
                        if (Math.random() >= MobManager.getActiveMobs().get(entityId).getGlitch()) {
                            MobManager.damageMob(entity, 2, caster, false);
                        }
                    }
                }

                radius[0] += speed;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (radius[0] > maxRadius) {
                    this.cancel();
                    return;
                }

                int points = 64;
                for (int i = 0; i < points; i++) {
                    double angle = 2 * Math.PI * i / points;
                    double x = Math.cos(angle) * radius[0];
                    double z = Math.sin(angle) * radius[0];
                    Location waveLoc = groundCenter.clone().add(x, waveHeight, z);
                    caster.spawnParticle(Particle.DUST, waveLoc, 1, 0, 0, 0, 0, orangeDust);
                }
                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, PARTICLE_RENDER_INTERVAL);
    }

}
