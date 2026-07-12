package aeternum.spells.enums;

import aeternum.Aeternum;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.stream.Collectors;



import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.stream.Collectors;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.stream.Collectors;

public class OmnislashCloneAbility {
    private final Plugin plugin;
    private final Map<Player, ArmorStand> activeClones = new HashMap<>();
    private final Map<Player, BukkitTask> activeTasks = new HashMap<>();
    private final Map<Player, List<LivingEntity>> availableTargets = new HashMap<>();

    public OmnislashCloneAbility(Plugin plugin) {
        this.plugin = plugin;
    }

    public void executeOmnislash(Player caster) {
        if (activeClones.containsKey(caster)) {
            caster.sendMessage("§cOmnislash is already active!");
            return;
        }


        List<LivingEntity> targets = findAllTargetsInRadius(caster, 8.0);

        if (targets.isEmpty()) {
            caster.sendMessage("§cNo targets found in radius!");
            return;
        }


        ArmorStand clone = createPlayerClone(caster, caster.getLocation());
        activeClones.put(caster, clone);
        availableTargets.put(caster, new ArrayList<>(targets));


        startRandomSlashSequence(caster, clone, 0);

        caster.playSound(caster.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1.0f, 1.2f);
    }

    private List<LivingEntity> findAllTargetsInRadius(Player caster, double radius) {
        Location center = caster.getLocation();
        return center.getNearbyLivingEntities(radius).stream()
                .filter(entity -> entity != caster)
                .filter(entity -> !entity.isDead())
                .filter(entity -> entity instanceof Monster || (entity instanceof Player && entity != caster))
                .filter(entity -> {
                    if (activeClones.containsKey(caster)) {
                        ArmorStand clone = activeClones.get(caster);
                        return clone.hasLineOfSight(entity);
                    }
                    return caster.hasLineOfSight(entity);
                })
                .collect(Collectors.toList());
    }

    private void startRandomSlashSequence(Player caster, ArmorStand clone, int slashCount) {

        if (slashCount >= 12 || clone.isDead()) {
            finishOmnislash(caster, clone);
            return;
        }

        List<LivingEntity> targets = availableTargets.get(caster);

        if (targets.isEmpty()) {
            targets = findAllTargetsInRadius(caster, 8.0);
            availableTargets.put(caster, targets);

            if (targets.isEmpty()) {
                finishOmnislash(caster, clone);
                return;
            }
        }

        LivingEntity randomTarget = getRandomTarget(targets);

        if (randomTarget == null || randomTarget.isDead()) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                startRandomSlashSequence(caster, clone, slashCount + 1);
            }, 5L);
            return;
        }

        performCloneJumpAndSlash(caster, clone, randomTarget, slashCount);

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            startRandomSlashSequence(caster, clone, slashCount + 1);
        }, 5L);

        activeTasks.put(caster, task);
    }

    private LivingEntity getRandomTarget(List<LivingEntity> targets) {
        if (targets.isEmpty()) {
            return null;
        }
        return targets.get((int) (Math.random() * targets.size()));
    }

    private void performCloneJumpAndSlash(Player caster, ArmorStand clone, LivingEntity target, int slashNumber) {
        Location targetLocation = getRandomJumpPosition(target, 4.0);
        Location startLocation = clone.getLocation();

        playJumpAnimation(clone, startLocation, targetLocation);

        playTeleportEffects(startLocation);
        playTeleportEffects(targetLocation);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSlashEffects(clone, target, slashNumber);

            double damage = calculateSlashDamage(slashNumber);
            target.damage(damage, caster);

            applyKnockback(target, clone.getLocation());

            updateAvailableTargets(caster);

            showProgressMessage(caster, slashNumber);

        }, 3L);
    }

    private void updateAvailableTargets(Player caster) {
        List<LivingEntity> currentTargets = findAllTargetsInRadius(caster, 10.0);
        availableTargets.put(caster, currentTargets);
    }

    private Location getRandomJumpPosition(LivingEntity target, double maxDistance) {
        Location targetLoc = target.getLocation();

        double angle = Math.random() * 2 * Math.PI;
        double distance = 1.0 + (Math.random() * maxDistance);

        double x = Math.cos(angle) * distance;
        double z = Math.sin(angle) * distance;

        Location jumpLoc = targetLoc.clone().add(x, 0.1, z);

        jumpLoc = findSafeLocation(jumpLoc);

        jumpLoc.setDirection(targetLoc.toVector().subtract(jumpLoc.toVector()));

        return jumpLoc;
    }

    private Location findSafeLocation(Location location) {
        World world = location.getWorld();

        if (!location.getBlock().isPassable()) {
            for (int y = 0; y <= 2; y++) {
                Location checkLoc = location.clone().add(0, y, 0);
                if (checkLoc.getBlock().isPassable() &&
                        checkLoc.clone().add(0, 1, 0).getBlock().isPassable()) {
                    return checkLoc;
                }
            }

            return location.clone().add(
                    (Math.random() - 0.5) * 2,
                    1,
                    (Math.random() - 0.5) * 2
            );
        }

        return location;
    }

    private void playJumpAnimation(ArmorStand clone, Location start, Location end) {
        World world = start.getWorld();
        Vector direction = end.toVector().subtract(start.toVector());

        for (double t = 0; t <= 1; t += 0.08) {
            final double progress = t;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double x = progress * direction.getX();
                double z = progress * direction.getZ();
                double y = progress * direction.getY() + Math.sin(progress * Math.PI) * 2.5;

                Location newLocation = start.clone().add(x, y, z);

                if (progress < 0.9) {
                    newLocation.setDirection(direction);
                }

                clone.teleport(newLocation);

                if (progress > 0.1 && progress < 0.9) {
                    world.spawnParticle(Particle.CLOUD, clone.getLocation(), 3, 0.1, 0.1, 0.1, 0.02);
                    world.spawnParticle(Particle.CRIT, clone.getLocation(), 2, 0.05, 0.05, 0.05, 0);

                    if (progress % 0.2 < 0.1) {
                        world.spawnParticle(Particle.ELECTRIC_SPARK, clone.getLocation(), 1, 0.1, 0.1, 0.1, 0.01);
                    }
                }
            }, (long) (t * 6));
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            clone.teleport(end);
        }, 6L);
    }

    private ArmorStand createPlayerClone(Player original, Location location) {
        ArmorStand clone = location.getWorld().spawn(location, ArmorStand.class);

        clone.setVisible(false);
        clone.setGravity(false);
        clone.setInvulnerable(true);
        clone.setMarker(true);
        clone.setSmall(false);
        clone.setArms(true);
        clone.setBasePlate(false);

        clone.getEquipment().setHelmet(getPlayerHead(original));
        clone.getEquipment().setChestplate(original.getInventory().getChestplate());
        clone.getEquipment().setLeggings(original.getInventory().getLeggings());
        clone.getEquipment().setBoots(original.getInventory().getBoots());
        clone.getEquipment().setItemInMainHand(original.getInventory().getItemInMainHand());

        setAttackPose(clone);

        return clone;
    }

    private void setAttackPose(ArmorStand clone) {
        try {
            clone.setRightArmPose(new EulerAngle(Math.toRadians(-90), 0, 0));
        } catch (Exception e) {

        }
    }

    private ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setPlayerProfile(player.getPlayerProfile());
        head.setItemMeta(meta);
        return head;
    }

    private void playSlashEffects(ArmorStand clone, LivingEntity target, int slashNumber) {
        Location location = clone.getLocation();
        World world = location.getWorld();

        Particle mainParticle = getRandomSlashParticle();

        world.spawnParticle(Particle.SWEEP_ATTACK, location.add(0, 1, 0), 10, 0.6, 0.6, 0.6, 0);
        world.spawnParticle(mainParticle, target.getLocation().add(0, 1, 0), 12, 0.4, 0.6, 0.4, 0.2);

        if (Math.random() < 0.3) {
            world.spawnParticle(Particle.ELECTRIC_SPARK, target.getLocation(), 5, 0.3, 0.5, 0.3, 0.1);
        }
        if (Math.random() < 0.2) {
            world.spawnParticle(Particle.FIREWORK, target.getLocation(), 3, 0.2, 0.4, 0.2, 0.05);
        }

        float pitch = 0.8f + (float) (Math.random() * 0.4f);
        float volume = 1.0f + (slashNumber * 0.03f);

        world.playSound(location, Sound.ENTITY_PLAYER_ATTACK_SWEEP, volume, pitch);

        if (Math.random() < 0.4) {
            Sound[] extraSounds = {
                    Sound.ENTITY_PLAYER_ATTACK_STRONG,
                    Sound.ENTITY_PLAYER_ATTACK_CRIT,
                    Sound.ENTITY_BLAZE_SHOOT
            };
            Sound randomSound = extraSounds[(int) (Math.random() * extraSounds.length)];
            world.playSound(location, randomSound, volume * 0.7f, pitch * 1.1f);
        }

        if (slashNumber == 0 || slashNumber == 6) {
            world.spawnParticle(Particle.FLASH, location, 1);
        }

        if (slashNumber >= 10) {
            playFinalSlashEffect(clone.getLocation(), target.getLocation());
        }
    }

    private Particle getRandomSlashParticle() {
        Particle[] particles = {
                Particle.CRIT,
                Particle.DAMAGE_INDICATOR,
                Particle.ENCHANTED_HIT,
                Particle.WAX_OFF
        };
        return particles[(int) (Math.random() * particles.length)];
    }

    private void playFinalSlashEffect(Location cloneLocation, Location targetLocation) {
        World world = cloneLocation.getWorld();

        for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 12) {
            double x = Math.cos(angle) * 2.5;
            double z = Math.sin(angle) * 2.5;

            Location ringLoc = targetLocation.clone().add(x, 0.5, z);
            world.spawnParticle(Particle.FIREWORK, ringLoc, 2, 0, 0, 0, 0.1);
            world.spawnParticle(Particle.SWEEP_ATTACK, ringLoc, 1, 0, 0, 0, 0);
        }

        world.spawnParticle(Particle.EXPLOSION, targetLocation, 1, 0.5, 0.5, 0.5, 0);
        world.playSound(targetLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.5f);
    }

    private double calculateSlashDamage(int slashNumber) {
        double baseDamage = 5.0;
        double multiplier = 1.0 + (slashNumber * 0.08);
        double randomBonus = 1.0 + (Math.random() * 0.2);
        return baseDamage * multiplier * randomBonus;
    }

    private void applyKnockback(LivingEntity target, Location from) {
        Vector direction = target.getLocation().toVector().subtract(from.toVector()).normalize();
        direction.setY(0.2);
        target.setVelocity(direction.multiply(1.0));
    }

    private void playTeleportEffects(Location location) {
        World world = location.getWorld();
        world.spawnParticle(Particle.PORTAL, location, 10, 0.3, 0.5, 0.3, 0.1);
        world.spawnParticle(Particle.REVERSE_PORTAL, location, 5, 0.2, 0.4, 0.2, 0.05);
    }

    private void showProgressMessage(Player caster, int slashNumber) {
        int remaining = 12 - slashNumber - 1;
        int totalTargets = availableTargets.get(caster).size();

        String message;
        if (slashNumber % 4 == 0) {
            message = "§6Omnislash: §e" + remaining + "§6 strikes remaining";
        } else if (slashNumber % 4 == 1) {
            message = "§6Targets in range: §e" + totalTargets;
        } else if (slashNumber % 4 == 2) {
            message = "§6Rage: §c" + (slashNumber * 8) + "%";
        } else {
            message = "§6Bladestorm: §eACTIVE";
        }

        caster.sendActionBar(message);

        if (slashNumber == 5) {
            caster.sendActionBar("§6★ §eHalfway there! §6★");
        } else if (slashNumber == 10) {
            caster.sendActionBar("§6★ §cFINAL SLASHES! §6★");
        }
    }

    private void finishOmnislash(Player caster, ArmorStand clone) {
        BukkitTask task = activeTasks.remove(caster);
        if (task != null) {
            task.cancel();
        }

        if (clone != null && !clone.isDead()) {
            playCloneDespawnEffects(clone.getLocation());
            clone.remove();
        }

        int totalTargets = availableTargets.getOrDefault(caster, new ArrayList<>()).size();
        availableTargets.remove(caster);
        activeClones.remove(caster);

        caster.playSound(caster.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        caster.sendActionBar("§6Bladestorm finished! §eRandom chaos unleashed!");
    }

    private void playCloneDespawnEffects(Location location) {
        World world = location.getWorld();

        for (int i = 0; i < 10; i++) {
            Location particleLoc = location.clone().add(
                    (Math.random() - 0.5) * 1.5,
                    Math.random() * 2,
                    (Math.random() - 0.5) * 1.5
            );
            world.spawnParticle(Particle.SMOKE, particleLoc, 2, 0, 0, 0, 0.05);
            world.spawnParticle(Particle.ASH, particleLoc, 1, 0, 0, 0, 0.02);
        }

        world.playSound(location, Sound.BLOCK_FIRE_EXTINGUISH, 0.8f, 1.2f);
    }

    public void cancelOmnislash(Player caster) {
        ArmorStand clone = activeClones.remove(caster);
        if (clone != null && !clone.isDead()) {
            playCloneDespawnEffects(clone.getLocation());
            clone.remove();
        }

        BukkitTask task = activeTasks.remove(caster);
        if (task != null) {
            task.cancel();
        }

        availableTargets.remove(caster);
        caster.sendMessage("§cOmnislash cancelled");
    }

    public boolean isOmnislashActive(Player caster) {
        return activeClones.containsKey(caster);
    }

    public String getOmnislashStatus(Player caster) {
        if (!isOmnislashActive(caster)) {
            return "§cNot active";
        }

        int targetsInRange = availableTargets.getOrDefault(caster, new ArrayList<>()).size();
        return "§aActive - §e" + targetsInRange + "§a targets in range";
    }

    public LivingEntity findNearestTarget(Player player, double radius) {
        return player.getLocation().getNearbyLivingEntities(radius).stream()
                .filter(entity -> entity instanceof Monster)
                .filter(entity -> entity != player)
                .min(Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(player.getLocation())))
                .orElse(null);
    }
}