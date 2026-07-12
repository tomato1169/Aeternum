package aeternum.spells;

import aeternum.Aeternum;
import aeternum.Events.hidePlayers;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.spells.enums.*;
import aeternum.spells.runesPacket.airProjectileRune;
import aeternum.spells.runesPacket.earthProjectileRune;
import aeternum.spells.runesPacket.fireProjectileRune;
import aeternum.spells.runesPacket.waterProjectileRune;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.*;

@Getter
@Setter
public class MagicProjectile {

    private Player caster = null;
    private String spellId = "";
    private String rune = "";
    private final Location castLocation;
    private double baseDamage = 0;
    private final Particle particle;

    public MagicProjectile(Player caster, Location castLocation, String spellId, String rune,
                           double baseDamage, Particle particle) {
        this.caster = caster;
        this.spellId = spellId;
        this.rune = rune;
        this.baseDamage = baseDamage;
        this.particle = particle;
        this.castLocation = castLocation;
    }

    public void launch(Location target, String projectile, boolean fastcast) {
        double speed = fastcast ? 1 : 0.6;
        switch (projectile){
            case "arrow" -> {
                Arrow arrow = castLocation.getWorld().spawn(castLocation, Arrow.class);
                arrow.setShooter(caster);

                arrow.setVelocity(calculateVelocity(castLocation, target, false,speed));


                arrow.setGravity(false);
                arrow.setGlowing(true);

                arrow.setCustomName("MAGIC_" + spellId);
                arrow.setCustomNameVisible(false);

                arrow.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(arrow, particle, "arrow");
            }

            case "fireball" -> {
                Snowball fireball = castLocation.getWorld().spawn(castLocation, Snowball.class);
                fireball.setShooter(caster);

                fireball.setVelocity(calculateVelocity(castLocation, target, false,speed));

                fireball.setGravity(false);
                fireball.setGlowing(true);

                fireball.setCustomName("MAGIC_" + spellId);
                fireball.setCustomNameVisible(false);

                fireball.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(fireball, particle, "fireball");
            }
            case "iceball" -> {
                Snowball snowball = castLocation.getWorld().spawn(castLocation, Snowball.class);
                snowball.setShooter(caster);

                    snowball.setVelocity(calculateVelocity(castLocation, target, false,speed));

                snowball.setGravity(false);
                snowball.setGlowing(true);

                snowball.setCustomName("MAGIC_" + spellId);
                snowball.setCustomNameVisible(false);

                snowball.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(snowball, particle, "iceball");
            }
            case "airball" -> { //Не работает
                Snowball airball = castLocation.getWorld().spawn(castLocation, Snowball.class);
                airball.setShooter(caster);

                airball.setVelocity(calculateVelocity(castLocation, target, false,speed));

                airball.setGravity(false);
                airball.setGlowing(true);

                airball.setCustomName("MAGIC_" + spellId);
                airball.setCustomNameVisible(false);

                airball.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(airball, particle, "airball");
            }

            case "darkball" -> {
                Snowball darkball = castLocation.getWorld().spawn(castLocation, Snowball.class);
                darkball.setShooter(caster);

                darkball.setVelocity(calculateVelocity(castLocation, target, false,speed));

                darkball.setGravity(false);
                darkball.setGlowing(true);

                darkball.setCustomName("MAGIC_" + spellId);
                darkball.setCustomNameVisible(false);

                darkball.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(darkball, Particle.SQUID_INK, "darkball");
            }

            case "lightball" -> {
                Snowball lightball = caster.launchProjectile(Snowball.class);
                lightball.setShooter(caster);

                lightball.setVelocity(calculateVelocity(castLocation, target, false,speed));

                lightball.setGravity(false);
                lightball.setGlowing(true);

                lightball.setCustomName("MAGIC_" + spellId);
                lightball.setCustomNameVisible(false);

                lightball.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(lightball, Particle.GLOW, "lightball");
            }

            case "earthball" -> {
                Snowball earthball = castLocation.getWorld().spawn(castLocation, Snowball.class);
                earthball.setShooter(caster);

                earthball.setVelocity(calculateVelocity(castLocation, target, false,speed));

                earthball.setGravity(false);
                earthball.setGlowing(true);

                earthball.setCustomName("MAGIC_" + spellId);
                earthball.setCustomNameVisible(false);

                earthball.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(earthball, Particle.GLOW, "earthball");
            }

            case "lightning" -> {
                Arrow lightning = caster.launchProjectile(Arrow.class);
                lightning.setShooter(caster);
                if(fastcast){
                    lightning.setVelocity(calculateVelocity(castLocation, target, false,1.6));
                }else {
                    lightning.setVelocity(calculateVelocity(castLocation, target, false,0.8));
                }
                lightning.setGravity(false);
                lightning.setGlowing(true);

                lightning.setCustomName("MAGIC_" + spellId);
                lightning.setCustomNameVisible(false);

                lightning.setMetadata("magicData", new FixedMetadataValue(
                        Aeternum.getInstance(),
                        this.serialize()
                ));
                spawnParticleTrail(lightning, Particle.ELECTRIC_SPARK, "lightning");
            }

        }
    }

    private Vector calculateVelocity(Location from, Location to, boolean useGravity, double speed) {
        Vector direction = to.toVector().subtract(from.toVector());

        if (useGravity) {
            double distance = from.distance(to);
            double height = Math.min(distance * 0.3, 10.0);

            Vector horizontal = direction.clone();
            horizontal.setY(0).normalize().multiply(distance * 0.1 * speed);
            return new Vector(horizontal.getX(), height * 0.2, horizontal.getZ());
        } else {
            return direction.normalize().multiply(speed);
        }
    }

    public void spawnParticleTrail(Entity projectile, Particle baseParticle, String projectileType) {

        final Set[] pulledEntities = new Set[]{new HashSet<>()};
        Location location = projectile.getLocation();
        hidePlayers.hideEntity(caster, projectile);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (projectile.isDead() || !projectile.isValid() || projectile.getLocation().distance(location) >= 10) {
                    projectile.remove();
                    pulledEntities[0].clear();
                    this.cancel();
                    return;
                }

                Location loc = projectile.getLocation();
                World world = projectile.getWorld();
                switch (projectileType) {

                    case "fireball" -> fireEffect.createFireballTrail(loc, (Projectile) projectile, caster);

                    case "snowball" -> iceEffect.createIceballTrail(loc, caster);

                    case "earthball" -> {
                        Earth.createStoneMagnetTrail(loc, caster);
                        earthProjectileRune.defaultRune(caster, loc, pulledEntities[0], rune);
                    }

                    case "airball" -> airEffect.createAirBlastTrail(loc, caster);

                    case "lightning" -> lightningEffect.createLightningTrail(loc, caster);

                    case "lightball" -> lightEffect.createLightballTrail(loc, caster);

                    case "darkball" -> darkEffect.createDarkballTrail(loc, caster);

                    default -> world.spawnParticle(baseParticle, loc, 3, 0.2, 0.2, 0.2, 0.01);
                }
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L); // Каждые 2 тика
    }

    public static Particle.DustOptions getColor(int red, int green, int blue, float size) {
        return new Particle.DustOptions(
                Color.fromRGB(red, green, blue),
                size
        );
    }


    public static void createMagicImpactEffects(Player caster, LivingEntity entity, Location location, String spellId) throws SQLException {
        World world = location.getWorld();

        switch (spellId.toLowerCase()) {

        case "fireball" -> {
                world.spawnParticle(Particle.EXPLOSION, location, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.FLAME, location, 20, 1, 1, 1, 0.2);
                world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, location, 10, 1, 1, 1, 0.1);
                world.playSound(location, Sound.ENTITY_BLAZE_HURT, 1.0f, 1.0f);
            fireProjectileRune.defaultBurnExplosionDivisionRunes(caster, location, entity);
        }

        case "iceball" -> {
            world.spawnParticle(Particle.SNOWFLAKE, location, 25, 1.5, 1.5, 1.5, 0.15);
            world.spawnParticle(Particle.ITEM_SNOWBALL, location, 15, 1, 1, 1, 0.1);
            world.spawnParticle(Particle.CLOUD, location, 10, 1.2, 1.2, 1.2, 0.08);
            world.playSound(location, Sound.BLOCK_GLASS_BREAK, 1.0f, 0.7f);
            waterProjectileRune.defaultExplosionFrailtySlowRunes(caster, location, entity);

        }

        case "airball" -> {

                world.spawnParticle(Particle.CLOUD, location, 15, 2, 2, 2, 0.2);
                world.spawnParticle(Particle.SWEEP_ATTACK, location, 8, 1.5, 1.5, 1.5, 0);
                world.spawnParticle(Particle.WHITE_ASH, location, 12, 1.2, 1.2, 1.2, 0.1);
                world.playSound(location, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.0f, 1.0f);
            }

        case "darkball" -> {
                world.spawnParticle(Particle.SQUID_INK, location, 30, 1.5, 1.5, 1.5, 0.2);
                world.spawnParticle(Particle.LARGE_SMOKE, location, 15, 1.2, 1.2, 1.2, 0.15);
                world.spawnParticle(Particle.REVERSE_PORTAL, location, 10, 1, 1, 1, 0.1);
                world.playSound(location, Sound.ENTITY_WITHER_SHOOT, 1.0f, 0.8f);
            }

        case "lightball" -> {
                world.spawnParticle(Particle.GLOW, location, 25, 1.5, 1.5, 1.5, 0.18);
                world.spawnParticle(Particle.END_ROD, location, 20, 1.2, 1.2, 1.2, 0.12);
                world.spawnParticle(Particle.FIREWORK, location, 15, 1, 1, 1, 0.1);
                world.playSound(location, Sound.BLOCK_BELL_USE, 1.0f, 1.5f);
            }

        case "lightning" -> {
                world.spawnParticle(Particle.FLASH, location, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.ELECTRIC_SPARK, location, 30, 2, 3, 2, 0.3);
                world.spawnParticle(Particle.CRIT, location, 20, 1.5, 2, 1.5, 0.2);
                world.playSound(location, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f, 0.9f);
            }
        }

        world.spawnParticle(Particle.DAMAGE_INDICATOR, location.add(0, 1, 0), 5, 0.5, 0.5, 0.5, 0.1);
    }

    private Map<String, Object> serialize() {
        Map<String, Object> data = new HashMap<>();
        data.put("caster", caster.getName());
        data.put("spellId", spellId);
        data.put("rune", rune);
        data.put("baseDamage", baseDamage);
        data.put("particle", particle.name());
        return data;
    }
}