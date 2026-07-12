package aeternum.spells.enums;

import aeternum.Aeternum;
import org.bukkit.*;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;

import java.util.Collection;

public class lightninngAttackSword {




        public static void executeShadowStrike(Player caster, double radius) {
            Location castLocation = caster.getLocation();
            World world = castLocation.getWorld();


            Collection<LivingEntity> nearbyMobs = world.getNearbyLivingEntities(
                    castLocation,
                    radius,
                    entity -> entity != caster && entity instanceof Monster
            );

            for (LivingEntity mob : nearbyMobs) {
                createCloneAndAttack(caster, mob);
            }
        }

        private static void createCloneAndAttack(Player original, LivingEntity target) {
            Location behindTarget = getLocationBehindTarget(target);


            ArmorStand clone = createArmorStandClone(original, behindTarget);


            playCloneSpawnEffects(behindTarget);


            playAttackSequence(original, behindTarget, target);


            target.damage(5.0, original);

            Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                if (clone != null && !clone.isDead()) {
                    playCloneDespawnEffects(clone.getLocation());
                    clone.remove();
                }
            }, 20L);
        }

        private static Location getLocationBehindTarget(LivingEntity target) {
            Location targetLoc = target.getLocation().clone();
            Vector direction = targetLoc.getDirection().normalize().multiply(-1.5);
            return targetLoc.add(direction).add(0, 0.1, 0);
        }

        private static ArmorStand createArmorStandClone(Player original, Location location) {
            ArmorStand clone = location.getWorld().spawn(location, ArmorStand.class);

            clone.setVisible(false);
            clone.setGravity(false);
            clone.setInvulnerable(true);
            clone.setMarker(true);
            clone.setSmall(true);

            clone.getEquipment().setHelmet(getPlayerHead(original));
            clone.getEquipment().setChestplate(original.getInventory().getChestplate());
            clone.getEquipment().setLeggings(original.getInventory().getLeggings());
            clone.getEquipment().setBoots(original.getInventory().getBoots());
            clone.getEquipment().setItemInMainHand(original.getInventory().getItemInMainHand());

            clone.teleport(location.setDirection(original.getLocation().getDirection()));

            return clone;
        }

        private static ItemStack getPlayerHead(Player player) {
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setPlayerProfile(player.getPlayerProfile());
            head.setItemMeta(meta);
            return head;
        }

        private static void playCloneSpawnEffects(Location location) {
            World world = location.getWorld();
            world.spawnParticle(Particle.PORTAL, location, 30, 0.5, 1, 0.5, 0.1);
            world.spawnParticle(Particle.ELECTRIC_SPARK, location, 10, 0.4, 0.6, 0.4, 0.1);
            world.playSound(location, Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.5f);
        }

        private static void playAttackSequence(Player original, Location cloneLocation, LivingEntity target) {
            World world = cloneLocation.getWorld();

            original.swingMainHand();
            playSwordSweepEffect(cloneLocation, target.getLocation());

            world.playSound(cloneLocation, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
            world.playSound(cloneLocation, Sound.ENTITY_PLAYER_ATTACK_STRONG, 0.8f, 1.2f);
        }

        private static void playSwordSweepEffect(Location start, Location end) {
            World world = start.getWorld();
            Vector direction = end.toVector().subtract(start.toVector()).normalize();

            for (double i = 0; i <= 1; i += 0.2) {
                Location point = start.clone().add(direction.multiply(i * 2));
                world.spawnParticle(Particle.SWEEP_ATTACK, point.clone().add(0, 1, 0), 2, 0.1, 0.2, 0.1, 0);
            }

            world.spawnParticle(Particle.CRIT, start.clone().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0.1);
        }

        private static void playCloneDespawnEffects(Location location) {
            World world = location.getWorld();
            world.spawnParticle(Particle.SMOKE, location, 10, 0.3, 1, 0.3, 0.1);
            world.playSound(location, Sound.BLOCK_FIRE_EXTINGUISH, 0.5f, 1.5f);
        }
    }
