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
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class lightningEffect {

    public static void createLightningTrail(Location loc, Player p) {
        p.spawnParticle(Particle.ELECTRIC_SPARK, loc, 6, 0.4, 0.4, 0.4, 0.025);
        p.spawnParticle(Particle.CRIT, loc, 3, 0.3, 0.3, 0.3, 0.015);

        if (Math.random() < 0.3) {
            p.spawnParticle(Particle.FLASH, loc, 1, 0.1, 0.1, 0.1, 0);
            for (int i = 0; i < 3; i++) {
                double angle = Math.random() * 360;
                double distance = Math.random() * 0.8;
                double x = Math.cos(Math.toRadians(angle)) * distance;
                double z = Math.sin(Math.toRadians(angle)) * distance;
                p.spawnParticle(Particle.ELECTRIC_SPARK, loc.clone().add(x, 0, z), 1, 0, 0, 0, 0.01);
            }
        }

        p.spawnParticle(Particle.ASH, loc, 2, 0.2, 0.2, 0.2, 0.006);

        if (Math.random() < 0.08) {
            p.playSound(loc, Sound.BLOCK_FIRE_EXTINGUISH, 0.4f, 2.0f);
            p.playSound(loc, Sound.ENTITY_CREEPER_PRIMED, 0.3f, 2.5f);
        }
    }


    public static void createLightningStormEffect(Player caster, String rune) {
        final Location center = caster.getLocation();
        final double radius = 7.0;
        final int duration = 200;
        final int PARTICLE_INTERVAL = 3; // Партиклы раз в 3 тика
        final int DAMAGE_INTERVAL = 4;   // Урон раз в 4 тика

        Particle.DustOptions electricBlueDust = MagicProjectile.getColor(100, 150, 255, 1.2f);
        Particle.DustOptions lightBlueDust = MagicProjectile.getColor(150, 200, 255, 0.8f);

        final boolean[] isActive = {true};

        // Храним текущие позиции молний для цепной
        final List<Location> recentStrikes = new ArrayList<>();

        // Переменные для анимации (обновляются каждый тик)
        final double[] fieldRotation = {0};
        final int[] ticks = {0};

        // === ТАЙМЕР 1: ЛОГИКА (каждый тик) ===
        new BukkitRunnable() {
            @Override
            public void run() {
                ticks[0]++;

                if (ticks[0] >= duration || !isActive[0]) {
                    // Финал
                    for (int i = 0; i < 8; i++) {
                        double angle = 2 * Math.PI * i / 8;
                        double x = Math.cos(angle) * radius;
                        double z = Math.sin(angle) * radius;
                        Location particleLoc = center.clone().add(x, 0, z);
                        spawnVerticalLightningFast(caster, particleLoc, electricBlueDust, lightBlueDust);
                    }
                    caster.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.8f, 1.2f);
                    isActive[0] = false;
                    this.cancel();
                    return;
                }

                fieldRotation[0] += 0.02;

                if (ticks[0] % 15 == 0 && Math.random() < 0.7) {
                    spawnRandomLightningOptimized(center, radius, caster, recentStrikes);
                }

                // Цепная молния
                if (ticks[0] % 10 == 0 && recentStrikes.size() >= 2) {
                    createChainLightningOptimized(caster, recentStrikes, electricBlueDust);
                }

                recentStrikes.removeIf(loc -> ticks[0] - getStrikeTick(loc) > 40);

                if (ticks[0] % 50 == 0) {
                    caster.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.4f, 1.1f);
                }
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!isActive[0]) {
                    this.cancel();
                    return;
                }
                createElectricFieldOptimized(caster, center, radius, electricBlueDust, fieldRotation[0]);
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, PARTICLE_INTERVAL);
    }

    // Оптимизированный спавн молнии
    private static void spawnRandomLightningOptimized(Location center, double radius,
                                                      Player caster, List<Location> recentStrikes) {
        double angle = Math.random() * 2 * Math.PI;
        double distance = Math.random() * radius;
        double x = Math.cos(angle) * distance;
        double z = Math.sin(angle) * distance;
        Location strikeLocation = center.clone().add(x, 0, z);


        for (Entity entity : strikeLocation.getNearbyEntities(2, 3, 2)) {
            if (entity instanceof LivingEntity livingEntity && entity != caster) {
                applyLightningStrikeOptimized(caster, livingEntity, strikeLocation);
            }
        }

        spawnLightningVisual(caster, strikeLocation);
    }

    // Визуал молнии (редкие партиклы)
    private static void spawnLightningVisual(Player caster, Location strikeLocation) {
        Particle.DustOptions electricBlue = MagicProjectile.getColor(100, 150, 255, 1.2f);
        Particle.DustOptions lightBlue = MagicProjectile.getColor(150, 200, 255, 0.8f);

        new BukkitRunnable() {
            int step = 0;
            final int MAX_STEPS = 8;

            @Override
            public void run() {
                if (step >= MAX_STEPS) {
                    // Финальный эффект
                    caster.playSound(strikeLocation, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.6f, 1.5f);
                    for (int i = 0; i < 12; i++) {
                        double shockAngle = 2 * Math.PI * i / 12;
                        double shockRadius = 2.0;
                        double shockX = Math.cos(shockAngle) * shockRadius;
                        double shockZ = Math.sin(shockAngle) * shockRadius;
                        Location shockLoc = strikeLocation.clone().add(shockX, 0.1, shockZ);
                        caster.spawnParticle(Particle.ELECTRIC_SPARK, shockLoc, 1, 0.1, 0.1, 0.1, 0.05);
                    }
                    this.cancel();
                    return;
                }

                // Вертикальная молния (только основные точки, не каждые 0.3 блока)
                double y = 10 - step * 1.25;
                if (y >= 0) {
                    Location lightningLoc = strikeLocation.clone().add(0, y, 0);
                    double zigzag = Math.sin(y * 3) * 0.2;
                    lightningLoc.add(zigzag, 0, zigzag);

                    caster.spawnParticle(Particle.ELECTRIC_SPARK, lightningLoc, 1, 0.05, 0.05, 0.05, 0.1);

                    if (step % 2 == 0) {
                        caster.spawnParticle(Particle.DUST, lightningLoc, 1, 0.05, 0.05, 0.05, 0, electricBlue);
                    }
                }

                step++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }

    // Оптимизированное электрическое поле
    private static void createElectricFieldOptimized(Player p, Location center, double radius,
                                                     Particle.DustOptions electricBlue, double rotation) {
        // 4 точки вместо 8 (редкий рендер, можно меньше)
        for (int i = 0; i < 4; i++) {
            double angle = 2 * Math.PI * i / 4 + rotation;
            double distance = radius * 0.8;
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;
            Location fieldLoc = center.clone().add(x, 0.1, z);

            p.spawnParticle(Particle.ELECTRIC_SPARK, fieldLoc, 1, 0.1, 0.1, 0.1, 0);
            p.spawnParticle(Particle.DUST, fieldLoc, 1, 0.05, 0.05, 0.05, 0, electricBlue);
        }
    }

    // Оптимизированный удар молнии
    private static void applyLightningStrikeOptimized(Player p, LivingEntity entity, Location strikeLocation) {
        // Только один раз, без повторяющихся эффектов
        p.spawnParticle(Particle.ELECTRIC_SPARK, entity.getLocation().add(0, 1, 0), 8, 0.3, 0.5, 0.3, 0.1);
        p.spawnParticle(Particle.FIREWORK, entity.getLocation(), 4, 0.2, 0.4, 0.2, 0.05);
        p.playSound(entity.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 0.5f, 2.0f);

        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 2));
        entity.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0));

        MobManager.damageMob(entity, 5, p, false);
    }

    // Оптимизированная цепная молния
    private static void createChainLightningOptimized(Player p, List<Location> strikes,
                                                      Particle.DustOptions electricBlue) {
        if (strikes.size() < 2) return;

        Location from = strikes.get((int) (Math.random() * strikes.size()));
        Location to = strikes.get((int) (Math.random() * strikes.size()));

        if (from.distance(to) > 10) return;

        new BukkitRunnable() {
            int step = 0;
            final int STEPS = 5;

            @Override
            public void run() {
                if (step > STEPS) {
                    this.cancel();
                    return;
                }

                double progress = step / (double) STEPS;
                Location currentLoc = from.clone().add(
                        (to.getX() - from.getX()) * progress,
                        (to.getY() - from.getY()) * progress,
                        (to.getZ() - from.getZ()) * progress
                );

                p.spawnParticle(Particle.ELECTRIC_SPARK, currentLoc, 1, 0.1, 0.1, 0.1, 0.05);

                // Урон только в середине цепи
                if (step == STEPS / 2) {
                    for (Entity entity : currentLoc.getNearbyEntities(1, 1, 1)) {
                        if (entity instanceof LivingEntity livingEntity && entity != p) {
                            MobManager.damageMob(livingEntity, 2, p, false);
                        }
                    }
                }

                step++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }


    private static long getStrikeTick(Location loc) {
        return 0; // Упрощённо
    }

    // Быстрая вертикальная молния (без циклов)
    private static void spawnVerticalLightningFast(Player p, Location base,
                                                   Particle.DustOptions electricBlue,
                                                   Particle.DustOptions lightBlue) {
        for (double y = 10; y >= 0; y -= 1.5) { // Шаг 1.5 вместо 0.3
            Location lightningLoc = base.clone().add(0, y, 0);
            p.spawnParticle(Particle.ELECTRIC_SPARK, lightningLoc, 1, 0.05, 0.05, 0.05, 0.1);
            p.spawnParticle(Particle.DUST, lightningLoc, 1, 0.05, 0.05, 0.05, 0, electricBlue);
        }
    }
}
