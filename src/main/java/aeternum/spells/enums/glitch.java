package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import com.comphenix.protocol.PacketType;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class glitch {

    public static void playSpiderVerseGlitchEffect(LivingEntity entity, Player p) {
        World world = entity.getWorld();
        final Location originalLoc = entity.getLocation().clone();


        new BukkitRunnable() {
            int ticks = 0;
            int phase = 0; // 0-тряска, 1-заморозка, 2-исчезание, 3-появление

            @Override
            public void run() {
                if (ticks >= 20) {

                    entity.teleport(originalLoc);
                    entity.setInvisible(false);
                    this.cancel();
                    return;
                }

                switch (phase) {
                    case 0 -> {
                        phaseShakeAndDuplicate(p, entity, originalLoc, ticks);
                        if (ticks >= 5) phase = 1;
                    }
                    case 1 -> {
                        phaseFreezePose(p, entity, ticks);
                        if (ticks >= 10) phase = 2;
                    }

                    case 2 -> {
                        phaseDisappear(p,entity, ticks);
                        if (ticks >= 15) phase = 3;
                    }

                    case 3 -> phaseReappear(p, entity, originalLoc, ticks);

                }

                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }


    private static void phaseShakeAndDuplicate(Player p, LivingEntity entity, Location originalLoc, int tick) {
        double shakeX = (Math.random() - 0.5) * 0.5;
        double shakeZ = (Math.random() - 0.5) * 0.5;
        Location shakeLoc = originalLoc.clone().add(shakeX, 0, shakeZ);
        entity.teleport(shakeLoc);

        if (tick % 3 == 0) {
            spawnGhostClone(p, entity.getLocation());
        }

        spawnRGBParticles(p, entity.getLocation());
    }

    private static void phaseFreezePose(Player p, LivingEntity entity, int tick) {
        if (tick == 5) {
            Location freezePose = entity.getLocation().clone();
            freezePose.setPitch(-30f);
            freezePose.setYaw(freezePose.getYaw() + 45f);
            entity.teleport(freezePose);
        }

        if (tick % 2 == 0) {
            spawnHaloEffect(p, entity.getLocation());
        }
    }

    private static void phaseDisappear(Player p, LivingEntity entity, int tick) {
        double visibility = 1.0 - ((tick - 10) / 5.0);

        if (visibility < 0.3) {
            entity.setInvisible(true);
        }

        spawnPixelExplosion(p, entity.getLocation());
    }

    private static void phaseReappear(Player p, LivingEntity entity, Location originalLoc, int tick) {
        if (tick == 15) {
            entity.teleport(originalLoc);
            entity.setInvisible(false);
        }

        spawnPixelConvergence(p, originalLoc);
    }

    private static void spawnGhostClone(Player p, Location location) {
        for (int i = 0; i < 3; i++) {
            double angle = Math.random() * 2 * Math.PI;
            double distance = 0.5 + (Math.random() * 1.0);
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;

            Location cloneLoc = location.clone().add(x, 0, z);

            p.spawnParticle(Particle.CLOUD, cloneLoc, 8, 0.3, 0.5, 0.3, 0.05);

            spawnEntityOutline(p, cloneLoc);
        }
    }

    private static void spawnRGBParticles(Player p, Location location) {
        World world = location.getWorld();

        Particle.DustOptions[] rgbColors = {
                new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 0, 0), 0.7f),     // Красный
                new Particle.DustOptions(org.bukkit.Color.fromRGB(0, 255, 0), 0.7f),     // Зеленый
                new Particle.DustOptions(org.bukkit.Color.fromRGB(0, 0, 255), 0.7f),     // Синий
                new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 255, 0), 0.7f),   // Желтый
                new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 0, 255), 0.7f)    // Пурпурный
        };

        for (int i = 0; i < 12; i++) {
            Particle.DustOptions color = rgbColors[(int)(Math.random() * rgbColors.length)];

            double angle = Math.random() * 2 * Math.PI;
            double distance = Math.random() * 1.5;
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;
            double y = Math.random() * 2.0;

            Location particleLoc = location.clone().add(x, y, z);
            p.spawnParticle(Particle.DUST, particleLoc, 1, 0, 0, 0, 0, color);

            if (Math.random() < 0.3) {
                p.spawnParticle(Particle.ELECTRIC_SPARK, particleLoc, 1, 0.05, 0.05, 0.05, 0);
            }
        }
    }

    private static void spawnHaloEffect(Player p, Location location) {
        for (int i = 0; i < 16; i++) {
            double angle = 2 * Math.PI * i / 16;
            double radius = 1.2;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;

            Location haloLoc = location.clone().add(x, 1.5, z);

            Particle.DustOptions haloColor = (i % 2 == 0) ?
                    new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 255, 0), 1.0f) : // Желтый
                    new Particle.DustOptions(org.bukkit.Color.fromRGB(0, 255, 255), 1.0f);  // Голубой

            p.spawnParticle(Particle.DUST, haloLoc, 2, 0.1, 0.1, 0.1, 0, haloColor);
        }
    }

    private static void spawnPixelExplosion(Player p, Location location) {
        for (int i = 0; i < 20; i++) {
            double angle = Math.random() * 2 * Math.PI;
            double distance = 0.5 + (Math.random() * 2.0);
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;
            double y = Math.random() * 1.5;

            Location pixelLoc = location.clone().add(x, y, z);

            Particle.DustOptions pixelColor = Math.random() > 0.5 ?
                    new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 255, 255), 0.3f) : // Белый
                    new Particle.DustOptions(org.bukkit.Color.fromRGB(0, 0, 0), 0.3f);        // Черный

            p.spawnParticle(Particle.DUST, pixelLoc, 1, 0, 0, 0, 0, pixelColor);
        }

        p.playSound(location, Sound.BLOCK_GLASS_BREAK, 0.6f, 1.8f);
    }

    public static boolean tryDodgeMob(LivingEntity mob, Player caster) {
        double dodgeChance = MobManager.getActiveMobs().get(mob.getUniqueId()).getGlitch();

        if (Math.random() < dodgeChance) {
            glitch.playSpiderVerseGlitchEffect(mob, caster);
            Bukkit.broadcastMessage("§eDEBUG: Glitch chance = " + (dodgeChance * 100) + "%");
            return true;
        }
        return false;
    }

    private static void onSuccessfulDodge(LivingEntity mob, Player caster) {
        World world = mob.getWorld();

        /*
        if (caster != null) {
            caster.sendMessage("§d" + mob.getName() + " §5исказил реальность и уклонился!");
        } */

        world.spawnParticle(Particle.REVERSE_PORTAL, mob.getLocation().add(0, 1, 0), 10, 0.5, 1, 0.5, 0.1);

        world.playSound(mob.getLocation(), Sound.ITEM_TOTEM_USE, 0.7f, 1.3f);
    }

    private static void spawnPixelConvergence(Player p, Location location) {
        for (int i = 0; i < 15; i++) {
            double angle = Math.random() * 2 * Math.PI;
            double startDistance = 3.0;
            double startX = Math.cos(angle) * startDistance;
            double startZ = Math.sin(angle) * startDistance;
            double startY = Math.random() * 2.0;

            Location startLoc = location.clone().add(startX, startY, startZ);

            new BukkitRunnable() {
                double progress = 0;
                Location currentLoc = startLoc.clone();

                @Override
                public void run() {
                    if (progress >= 1.0) {
                        this.cancel();
                        return;
                    }

                    currentLoc = startLoc.clone().add(
                            (location.getX() - startLoc.getX()) * progress,
                            (location.getY() - startLoc.getY()) * progress,
                            (location.getZ() - startLoc.getZ()) * progress
                    );

                    Particle.DustOptions pixelColor = new Particle.DustOptions(
                            org.bukkit.Color.fromRGB(100, 200, 255), 0.4f // Голубой
                    );

                    p.spawnParticle(Particle.DUST, currentLoc, 1, 0, 0, 0, 0, pixelColor);

                    progress += 0.2;
                }
            }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
        }
    }

    private static void spawnEntityOutline(Player p, Location location) {
        double width = 0.6;
        double height = 1.8;

        for (double y = 0; y <= height; y += 0.2) {
            for (int side = 0; side < 4; side++) {
                double x = (side % 2 == 0) ? width : -width;
                double z = (side < 2) ? width : -width;

                Location outlineLoc = location.clone().add(x, y, z);
                p.spawnParticle(Particle.WHITE_ASH, outlineLoc, 1, 0, 0, 0, 0);
            }
        }
    }
}