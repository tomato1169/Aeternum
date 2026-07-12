package aeternum.spells.enums;

import aeternum.Aeternum;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.players.RaidManager;
import aeternum.spells.SpellManager;
import aeternum.spells.runesPacket.fireAreaRunes;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class fireEffect {

    public static void spawnBurnParticles(Location location, Player p) {

        for (int i = 0; i < 4; i++) {
            double angle = Math.random() * 2 * Math.PI;
            double distance = 0.3 + (Math.random() * 0.4);
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;
            double y = Math.random() * 1.5;

            Location particleLoc = location.clone().add(x, y, z);

            SpellManager.sendParticleToPlayer(p, particleLoc, Particle.FLAME, 1,0.05, 0.05, 0.05, 0.01 );


            if (Math.random() < 0.3) {
                SpellManager.sendParticleToPlayer(p, particleLoc, Particle.SMOKE, 1,0.05, 0.05, 0.05, 0.01 );
                p.spawnParticle(Particle.SMOKE, particleLoc, 1, 0.02, 0.02, 0.02, 0.005);
            }
        }

        p.spawnParticle(Particle.LAVA, location.clone().add(0, 1, 0), 2, 0.2, 0.3, 0.2, 0);
    }


    public static void createFireballTrail(Location loc, Projectile projectile, Player p) {


        p.spawnParticle(Particle.FLAME, loc, 5, 0.3, 0.3, 0.3, 0.02);
        p.spawnParticle(Particle.LARGE_SMOKE, loc, 3, 0.4, 0.4, 0.4, 0.01);


        if (Math.random() < 0.2) {
            p.spawnParticle(Particle.LAVA, loc, 2, 0.2, 0.2, 0.2, 0.01);
            p.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 1, 0.3, 0.3, 0.3, 0.005);
        }

        Vector direction = (projectile).getVelocity().normalize().multiply(-0.5);
        Location behind = loc.clone().add(direction);
        p.spawnParticle(Particle.ASH, behind, 2, 0.1, 0.1, 0.1, 0.005);


        if (Math.random() < 0.05) {
            p.playSound(loc, Sound.BLOCK_FIRE_AMBIENT, 0.3f, 1.5f);
        }
    }


    public static void createMagicExplosion(Location center, double radius, Player damager) {

        damager.spawnParticle(Particle.EXPLOSION, center, 1, 0, 0, 0, 0);
        damager.spawnParticle(Particle.FLAME, center, 15, radius, radius, radius, 0.1);
        damager.spawnParticle(Particle.LARGE_SMOKE, center, 10, radius, radius, radius, 0.05);

        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (entity instanceof LivingEntity nearbyMob && entity != center && !(entity instanceof Player) && RaidManager.getRaidByPlayer(damager).getEntitiesForRaid().contains(entity)) {
                double areaDamage = 8.0;

                ActiveMob mobInfo = MobManager.getActiveMobs().get(nearbyMob.getUniqueId());
                if (mobInfo != null) {
                    MobManager.damageMob(nearbyMob, (int) areaDamage, damager, false);
                }
                damager.spawnParticle(Particle.FLAME, nearbyMob.getLocation(), 3, 0.5, 1, 0.5, 0.05);
            }
        }
        damager.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    public static void createFireWallEffect(Player caster) {
        Location start = caster.getLocation();
        Vector direction = start.getDirection().setY(0).normalize();
        Vector perpendicular = new Vector(-direction.getZ(), 0, direction.getX()).normalize();

        Location center = start.clone().add(direction.multiply(2));

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 200) {
                    this.cancel();
                    return;
                }
                for (int i = -7/2; i <= 7/2; i++) {
                    Location columnLoc = center.clone().add(perpendicular.clone().multiply(i));
                    fireEffect.createDenseFireColumn(columnLoc, caster);
                    if(ticks % 10 == 0){
                        for(Entity entity : columnLoc.getNearbyEntities(1.5,1.5,1.5)){
                            if(entity instanceof LivingEntity living && entity != caster){
                                fireAreaRunes.damageFire(caster, living, 10,5);
                            }
                        }
                    }
                    if (ticks % 4 == 0) {
                        fireEffect.createColumnOutline(columnLoc, caster);
                    }
                    if (ticks % 40 == 0) {
                        columnLoc.getWorld().playSound(columnLoc, Sound.BLOCK_FIRE_AMBIENT, 0.3f, 0.9f);
                    }
                }
                ticks += 2;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }




    public static void createDenseFireColumn(Location location, Player p) {
        for (int i = 0; i < 5; i++) {
            double x = (Math.random() - 0.5) * 0.8;
            double y = Math.random() * 1.2;
            double z = (Math.random() - 0.5) * 0.8;

            Location particleLoc = location.clone().add(x, y, z);
            p.spawnParticle(Particle.FLAME, particleLoc, 1, 0, 0, 0, 0.01);
        }
    }


    public static void createColumnOutline(Location location, Player p) {
        for (double y = 0; y <= 1; y += 0.25) {

            p.spawnParticle(Particle.SOUL_FIRE_FLAME,
                    location.clone().add(-0.4, y, 0), 1, 0, 0, 0, 0);
            p.spawnParticle(Particle.SOUL_FIRE_FLAME,
                    location.clone().add(0.4, y, 0), 1, 0, 0, 0, 0);
            p.spawnParticle(Particle.SOUL_FIRE_FLAME,
                    location.clone().add(0, y, -0.4), 1, 0, 0, 0, 0);
            p.spawnParticle(Particle.SOUL_FIRE_FLAME,
                    location.clone().add(0, y, 0.4), 1, 0, 0, 0, 0);

            p.spawnParticle(Particle.SMALL_FLAME,
                    location.clone().add(-0.4, y, -0.4), 1, 0, 0, 0, 0);
            p.spawnParticle(Particle.SMALL_FLAME,
                    location.clone().add(0.4, y, -0.4), 1, 0, 0, 0, 0);
            p.spawnParticle(Particle.SMALL_FLAME,
                    location.clone().add(-0.4, y, 0.4), 1, 0, 0, 0, 0);
            p.spawnParticle(Particle.SMALL_FLAME,
                    location.clone().add(0.4, y, 0.4), 1, 0, 0, 0, 0);
        }
    }


}




