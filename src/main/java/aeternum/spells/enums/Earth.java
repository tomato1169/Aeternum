package aeternum.spells.enums;

import aeternum.Aeternum;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Earth {

    public static void createStoneMagnetTrail(Location loc, Player p) {
        p.spawnParticle(Particle.BLOCK, loc, 5, 0.3, 0.3, 0.3, 0.02, Material.STONE.createBlockData());
        p.spawnParticle(Particle.FALLING_DUST, loc, 4, 0.4, 0.4, 0.4, 0.015, Material.DIRT.createBlockData());

        double time = System.currentTimeMillis() * 0.005;
        for (int i = 0; i < 3; i++) {
            double angle = time + (i * 2 * Math.PI / 3);
            double radius = 0.8;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            p.spawnParticle(Particle.ASH, loc.clone().add(x, 0.3, z), 2, 0.1, 0.1, 0.1, 0.008);
        }

        if (Math.random() < 0.2) {
            p.spawnParticle(Particle.CRIT, loc, 3, 0.5, 0.2, 0.5, 0.01);
        }

        if (Math.random() < 0.04) {
            p.playSound(loc, Sound.BLOCK_STONE_BREAK, 0.3f, 0.8f);
        }
    }


}
