package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import aeternum.players.ActionBar;
import com.comphenix.protocol.wrappers.EnumWrappers;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.*;

public class Epicenter {


    public static void createEpicenterEffect(Player caster) {

        Location center = caster.getLocation();
        World world = center.getWorld();
        final double[] currentRadius = {1.5};
        final double maxRadius = 10.0;
        final int duration = 10 * 20;


        Particle.DustOptions brownDust = new Particle.DustOptions(
                org.bukkit.Color.fromRGB(139, 69, 19), // Коричневый
                1.5f
        );

        Particle.DustOptions blackDust = new Particle.DustOptions(
                org.bukkit.Color.fromRGB(10, 10, 10), // Черный
                1.2f
        );

        final Map<LivingEntity, Long> launchedMobs = new HashMap<>();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration) {
                    this.cancel();
                    world.playSound(center, Sound.BLOCK_ANVIL_LAND, 0.6f, 0.5f);
                    return;
                }

                if (ticks % 20 == 0 && currentRadius[0] < maxRadius) {
                    currentRadius[0] += 0.5;
                }

                createEarthRing(world, center, currentRadius[0], brownDust);

                if (ticks % 5 == 0) {
                    spawnRandomSpikes(world, center, currentRadius[0], blackDust, caster, launchedMobs);
                }

                if (ticks % 10 == 0) {
                    launchedMobs.entrySet().removeIf(entry ->
                            !entry.getKey().isValid() ||
                                    System.currentTimeMillis() - entry.getValue() > 1000
                    );
                }

                if (ticks % 40 == 0) {
                    world.playSound(center, Sound.BLOCK_GRAVEL_BREAK, 0.4f, 0.7f);
                }

                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
    }

    private static void createEarthRing(World world, Location center, double radius, Particle.DustOptions brownDust) {
        int points = Math.max(16, (int) (radius * 4));

        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;


            for (double y = 0; y <= 1.5; y += 0.3) {
                Location ringLoc = center.clone().add(x, y, z);


                world.spawnParticle(Particle.DUST, ringLoc, 1, 0.1, 0.1, 0.1, 0, brownDust);

                if (y % 0.6 < 0.1) {
                    world.spawnParticle(Particle.BLOCK, ringLoc, 1, 0.05, 0.05, 0.05, 0, Material.DIRT.createBlockData());
                }
            }
        }
    }

    private static void spawnRandomSpikes(World world, Location center, double radius,
                                          Particle.DustOptions blackDust, Player caster,
                                          Map<LivingEntity, Long> launchedMobs) {
        int spikeCount = 5 + (int)(Math.random() * 3);

        for (int i = 0; i < spikeCount; i++) {
            double angle = Math.random() * 2 * Math.PI;
            double distance = Math.random() * radius;
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;

            Location spikeBase = center.clone().add(x, 0, z);

            createSpikeAnimation(world, spikeBase, blackDust, caster, launchedMobs);
        }
    }

    private static void createSpikeAnimation(World world, Location base, Particle.DustOptions blackDust,
                                             Player caster, Map<LivingEntity, Long> launchedMobs) {
        new BukkitRunnable() {
            double height = 0;
            boolean hasDamaged = false;

            @Override
            public void run() {
                if (height > 2.0) {
                    this.cancel();
                    return;
                }

                Location spikeLoc = base.clone().add(0, height, 0);

                world.spawnParticle(Particle.DUST, spikeLoc, 2, 0.1, 0.1, 0.1, 0, blackDust);

                world.spawnParticle(Particle.BLOCK, spikeLoc, 1, 0.05, 0.05, 0.05, 0, Material.OBSIDIAN.createBlockData());

                if (height >= 1.5 && !hasDamaged) {
                    hasDamaged = true;
                    applySpikeDamage(world, base, caster, launchedMobs);
                }

                height += 0.4;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }

    private static void applySpikeDamage(World world, Location spikeLocation, Player caster,
                                         Map<LivingEntity, Long> launchedMobs) {
        for (Entity entity : spikeLocation.getNearbyEntities(1.5, 2, 1.5)) {
            if (entity instanceof LivingEntity livingEntity && entity != caster) {

                if (launchedMobs.containsKey(livingEntity)) {
                    continue;
                }

                    MobManager.damageMob(livingEntity, 8, caster, false);
                    spawnDamageParticles(livingEntity.getLocation());


                Vector launch = new Vector(0, 0.6, 0);
                livingEntity.setVelocity(launch);

                livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));

                launchedMobs.put(livingEntity, System.currentTimeMillis());

                world.playSound(spikeLocation, Sound.BLOCK_STONE_BREAK, 0.5f, 0.8f);

                world.spawnParticle(Particle.CLOUD, livingEntity.getLocation(), 8, 0.2, 0.3, 0.2, 0.05);
            }
        }
    }

    private static void spawnDamageParticles(Location location) {
        World world = location.getWorld();

        for (int i = 0; i < 8; i++) {
            double angle = 2 * Math.PI * i / 8;
            double x = Math.cos(angle) * 0.5;
            double z = Math.sin(angle) * 0.5;
            Location particleLoc = location.clone().add(x, 0.5, z);

            world.spawnParticle(Particle.DAMAGE_INDICATOR, particleLoc, 2, 0.1, 0.1, 0.1, 0);
        }

        world.spawnParticle(Particle.BLOCK, location.add(0, 1, 0),
                15, 0.4, 0.6, 0.4, 0.2, Material.DIRT.createBlockData());
    }

        private static void updateActionBar(Player player, int secondsPassed) {
        int secondsRemaining = 10 - secondsPassed;
        StringBuilder actionBar = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            if (i < secondsRemaining) {
                actionBar.append("§6■ "); // Золотые - оставшееся время
            } else {
                actionBar.append("§f■ "); // Белые - прошедшее время
            }
        }

        actionBar.append("§7(").append(secondsRemaining).append("s)");

        ActionBar.actionbar(player, 1, actionBar.toString());
    }

}
