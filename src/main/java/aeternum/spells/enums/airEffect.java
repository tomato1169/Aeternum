package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class airEffect  {

    public static void createAirBlastTrail(Location loc, Player p) {

        p.spawnParticle(Particle.CLOUD, loc, 8, 0.3, 0.3, 0.3, 0.02);
        p.spawnParticle(Particle.SWEEP_ATTACK, loc, 2, 0.4, 0.4, 0.4, 0.015);

        double time = System.currentTimeMillis() * 0.01;
        for (int i = 0; i < 4; i++) {
            double angle = time + (i * Math.PI / 2);
            double x = Math.cos(angle) * 0.5;
            double z = Math.sin(angle) * 0.5;
            p.spawnParticle(Particle.FALLING_DUST, loc.clone().add(x, 0.2, z), 1, 0, 0, 0, 0, Material.OAK_LEAVES.createBlockData());
        }


        if (Math.random() < 0.3) {
            p.spawnParticle(Particle.CRIT, loc, 4, 0.2, 0.2, 0.2, 0.03);
        }

        if (Math.random() < 0.05) {
            p.playSound(loc, Sound.ENTITY_CREEPER_PRIMED, 0.2f, 2.0f);
        }
    }

    public static void spawnAirHitParticles(Location location) {
        World world = location.getWorld();

        for (int i = 0; i < 8; i++) {
            double angle = 2 * Math.PI * i / 8;
            double x = Math.cos(angle) * 0.5;
            double z = Math.sin(angle) * 0.5;
            Location particleLoc = location.clone().add(x, 0.5, z);

            world.spawnParticle(Particle.CLOUD, particleLoc, 2, 0.1, 0.1, 0.1, 0.05);
        }
    }

    public static void playBorderEffect(Location center, double radius, Player p) {
        World world = center.getWorld();
        for (int i = 0; i < 360; i += 10) {
            double angle = Math.toRadians(i);
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            Location point = new Location(world, x, center.getY(), z);

            p.spawnParticle(Particle.CLOUD, point, 3, 0.1, 0.5, 0.1, 0.01);
            p.spawnParticle(Particle.ELECTRIC_SPARK, point, 1, 0, 0, 0, 0);
        }
    }

    public static void playVortexEffect(Location center, double radius, Player p) {
        World world = center.getWorld();

        for (double r = radius; r > 0; r -= 0.3) {
            for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 8) {
                double x = Math.cos(angle) * r;
                double z = Math.sin(angle) * r;

                Location particleLoc = center.clone().add(x, 0.1, z);
                p.spawnParticle(Particle.CLOUD, particleLoc, 1, 0, 0.1, 0, 0.05);
                p.spawnParticle(Particle.SWEEP_ATTACK, particleLoc, 1, 0, 0, 0, 0);
            }
        }

        p.spawnParticle(Particle.CLOUD, center, 30, 1.0, 1.0, 1.0, 0.3);
        p.spawnParticle(Particle.SWEEP_ATTACK, center, 15, 1.5, 1.5, 1.5, 0);
    }

    public static void playMobPullEffects(LivingEntity mob, Player p) {
        World world = mob.getWorld();

        for (int i = 0; i < 5; i++) {
            Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                p.spawnParticle(Particle.CLOUD, mob.getLocation().add(0, 1, 0), 3, 0.3, 0.5, 0.3, 0.1);
                p.spawnParticle(Particle.SWEEP_ATTACK, mob.getLocation(), 2, 0.2, 0.3, 0.2, 0);
            }, i * 3L);
        }
    }
}
