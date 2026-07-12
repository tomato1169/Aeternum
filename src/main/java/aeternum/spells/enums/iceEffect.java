package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.spells.MagicProjectile;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class iceEffect {

    public static void applyFreezeEffect(LivingEntity entity, int durationTicks, Player caster) {
        Location loc = entity.getLocation();
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= durationTicks || !entity.isValid()) {
                    spawnThawEffect(entity.getLocation(), caster);
                    this.cancel();
                    return;
                }
                spawnFreezeParticles(entity.getLocation(), caster);

                if (ticks % 30 == 0) {
                    caster.playSound(entity.getLocation(), Sound.BLOCK_GLASS_HIT, 0.2f, 0.8f);
                }

                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 5L);
    }


    public static void spawnFreezeParticles(Location location, Player p) {

        for (int i = 0; i < 6; i++) {
            double angle = 2 * Math.PI * i / 6;
            double distance = 0.8;
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;
            double y = 0.5 + (Math.random());

            Location particleLoc = location.clone().add(x, y, z);

            Particle.DustOptions iceColor = MagicProjectile.getColor(150,200,255, 0.8f);

            p.spawnParticle(Particle.DUST, particleLoc, 1, 0.1, 0.1, 0.1, 0, iceColor);

            p.spawnParticle(Particle.SNOWFLAKE, particleLoc, 1, 0.05, 0.05, 0.05, 0);
        }

        p.spawnParticle(Particle.ITEM_SNOWBALL, location.clone().add(0, 0.1, 0),
                3, 0.5, 0.1, 0.5, 0);
    }

    public static void spawnThawEffect(Location location, Player p) {

        for (int i = 0; i < 8; i++) {
            p.spawnParticle(Particle.SPLASH, location.clone().add(0, 1, 0),
                    5, 0.3, 0.5, 0.3, 0.1);
        }

        p.playSound(location, Sound.BLOCK_GLASS_BREAK, 0.5f, 1.2f);
    }


    public static void createAnimatedSnowflake(Player player) {
        Location center = player.getLocation().clone();

        new BukkitRunnable() {
            double rotation = 0;
            int duration = 0;

            @Override
            public void run() {

                for (int i = 0; i < 8; i++) {
                    double angle = Math.toRadians(i * 45 + rotation);
                    double cos = Math.cos(angle);
                    double sin = Math.sin(angle);

                    for (int j = 1; j <= 10; j++) {
                        Location particleLoc = center.clone().add(cos * j, 0, sin * j);
                        player.spawnParticle(Particle.SNOWFLAKE, particleLoc, 1, 0, 0, 0, 0);

                        if(j % 3 == 0) {
                            player.spawnParticle(Particle.END_ROD, particleLoc, 1, 0.1, 0.1, 0.1, 0.01);
                        }
                    }
                }

                player.spawnParticle(Particle.GLOW, center, 3, 0.3, 0.1, 0.3, 0.02);

                rotation += 10;
                duration++;

                if (duration >= 100) {
                    player.spawnParticle(Particle.SNOWFLAKE, center, 30, 2, 0.5, 2, 0.1);
                    this.cancel();
                }
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }

    public static void createIceballTrail(Location loc, Player p) {
        p.spawnParticle(Particle.SNOWFLAKE, loc, 4, 0.3, 0.3, 0.3, 0.015);
        p.spawnParticle(Particle.ITEM_SNOWBALL, loc, 2, 0.2, 0.2, 0.2, 0.01);

        for (int i = 0; i < 3; i++) {
            double angle = Math.toRadians(i * 120);
            double x = Math.cos(angle) * 0.5;
            double z = Math.sin(angle) * 0.5;
            p.spawnParticle(Particle.END_ROD, loc.clone().add(x, 0, z), 1, 0, 0, 0, 0.005);
        }

        if (Math.random() < 0.15) {
            p.spawnParticle(Particle.CRIT, loc, 2, 0.4, 0.4, 0.4, 0.02);
        }

        p.spawnParticle(Particle.CLOUD, loc, 1, 0.2, 0.2, 0.2, 0.003);

        if (Math.random() < 0.03) {
            p.playSound(loc, Sound.BLOCK_GLASS_HIT, 0.2f, 2.0f);
        }
    }

}
