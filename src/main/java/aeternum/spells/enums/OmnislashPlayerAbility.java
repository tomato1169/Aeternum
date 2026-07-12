package aeternum.spells.enums;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.stream.Collectors;

public class OmnislashPlayerAbility {
    private final Plugin plugin;
    private final Map<Player, BukkitTask> activeTasks = new HashMap<>();
    private final Map<Player, List<LivingEntity>> availableTargets = new HashMap<>();
    private final Set<Player> immunePlayers = new HashSet<>();

    public OmnislashPlayerAbility(Plugin plugin) {
        this.plugin = plugin;
    }

    public void executeOmnislash(Player caster) {
        if (activeTasks.containsKey(caster)) {
            caster.sendMessage("§cOmnislash is already active!");
            return;
        }

        List<LivingEntity> targets = findAllTargetsInRadius(caster, 8.0);

        if (targets.isEmpty()) {
            caster.sendMessage("§cNo targets found in radius!");
            return;
        }

        makePlayerInvulnerable(caster);

        availableTargets.put(caster, new ArrayList<>(targets));

        startPlayerSlashSequence(caster, 0);

        caster.playSound(caster.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1.0f, 1.2f);
    }

    private void makePlayerInvulnerable(Player player) {
        immunePlayers.add(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INSTANT_DAMAGE, 100, 255, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1, true, false));

        playActivationEffects(player.getLocation());
    }

    private List<LivingEntity> findAllTargetsInRadius(Player caster, double radius) {
        Location center = caster.getLocation();
        return center.getNearbyLivingEntities(radius).stream()
                .filter(entity -> entity != caster)
                .filter(entity -> !entity.isDead())
                .filter(entity -> entity instanceof Monster || (entity instanceof Player && entity != caster))
                .filter(caster::hasLineOfSight)
                .collect(Collectors.toList());
    }

    private void startPlayerSlashSequence(Player caster, int slashCount) {
        if (slashCount >= 12) {
            finishOmnislash(caster);
            return;
        }

        List<LivingEntity> targets = availableTargets.get(caster);

        if (targets.isEmpty()) {
            targets = findAllTargetsInRadius(caster, 8.0);
            availableTargets.put(caster, targets);

            if (targets.isEmpty()) {
                finishOmnislash(caster);
                return;
            }
        }

        LivingEntity randomTarget = getRandomTarget(targets);

        if (randomTarget == null || randomTarget.isDead()) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                startPlayerSlashSequence(caster, slashCount + 1);
            }, 4L);
            return;
        }

        performPlayerJumpAndSlash(caster, randomTarget, slashCount);

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> startPlayerSlashSequence(caster, slashCount + 1), 5L);

        activeTasks.put(caster, task);
    }

    private LivingEntity getRandomTarget(List<LivingEntity> targets) {
        if (targets.isEmpty()) {
            return null;
        }
        return targets.get((int) (Math.random() * targets.size()));
    }

    private void performPlayerJumpAndSlash(Player caster, LivingEntity target, int slashNumber) {
        Location targetLocation = getPlayerJumpPosition(target, 3.0);
        Location startLocation = caster.getLocation();

        playPlayerJumpAnimation(caster, startLocation, targetLocation);

        playTeleportEffects(startLocation);
        playTeleportEffects(targetLocation);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playPlayerSlashEffects(caster, target, slashNumber);

            double damage = calculateSlashDamage(slashNumber);
            target.damage(damage, caster);

            applyKnockback(target, caster.getLocation());

            caster.swingMainHand();

            updateAvailableTargets(caster);

            showProgressMessage(caster, slashNumber);

        }, 3L);
    }

    private void updateAvailableTargets(Player caster) {
        List<LivingEntity> currentTargets = findAllTargetsInRadius(caster, 10.0);
        availableTargets.put(caster, currentTargets);
    }

    private Location getPlayerJumpPosition(LivingEntity target, double maxDistance) {
        Location targetLoc = target.getLocation();

        double angle = Math.random() * 2 * Math.PI;
        double distance = 1.5 + (Math.random() * maxDistance);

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

    private void playPlayerJumpAnimation(Player player, Location start, Location end) {
        World world = start.getWorld();
        Vector direction = end.toVector().subtract(start.toVector());

        for (double t = 0; t <= 1; t += 0.1) {
            final double progress = t;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double x = progress * direction.getX();
                double z = progress * direction.getZ();
                double y = progress * direction.getY() + Math.sin(progress * Math.PI) * 1.5; // Меньшая высота для игрока

                Location newLocation = start.clone().add(x, y, z);

                if (progress < 0.9) {
                    newLocation.setDirection(direction);
                }

                player.teleport(newLocation);

                if (progress > 0.1 && progress < 0.9) {
                    world.spawnParticle(Particle.CLOUD, player.getLocation(), 2, 0.1, 0.1, 0.1, 0.02);
                    world.spawnParticle(Particle.CRIT, player.getLocation(), 1, 0.05, 0.05, 0.05, 0);

                    if (progress % 0.3 < 0.1) {
                        world.spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation().add(0, 1, 0), 2, 0.3, 0.5, 0.3, 0.01);
                    }
                }
            }, (long) (t * 4));
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.teleport(end);
        }, 4L);
    }

    private void playPlayerSlashEffects(Player player, LivingEntity target, int slashNumber) {
        Location location = player.getLocation();
        World world = location.getWorld();

        Particle mainParticle = getRandomSlashParticle();

        world.spawnParticle(Particle.SWEEP_ATTACK, location.add(0, 1, 0), 15, 0.8, 0.8, 0.8, 0);
        world.spawnParticle(mainParticle, target.getLocation().add(0, 1, 0), 15, 0.5, 0.7, 0.5, 0.3);

        if (Math.random() < 0.4) {
            world.spawnParticle(Particle.ELECTRIC_SPARK, target.getLocation(), 8, 0.4, 0.6, 0.4, 0.1);
        }
        if (Math.random() < 0.3) {
            world.spawnParticle(Particle.FIREWORK, target.getLocation(), 5, 0.3, 0.5, 0.3, 0.05);
        }

        float pitch = 0.8f + (float) (Math.random() * 0.4f);
        float volume = 1.2f + (slashNumber * 0.04f);

        world.playSound(location, Sound.ENTITY_PLAYER_ATTACK_SWEEP, volume, pitch);
        world.playSound(location, Sound.ENTITY_PLAYER_ATTACK_STRONG, volume * 0.8f, pitch * 1.2f);

        if (Math.random() < 0.5) {
            Sound[] extraSounds = {
                    Sound.ENTITY_PLAYER_ATTACK_CRIT,
                    Sound.ENTITY_BLAZE_SHOOT,
                    Sound.ITEM_TRIDENT_THROW
            };
            Sound randomSound = extraSounds[(int) (Math.random() * extraSounds.length)];
            world.playSound(location, randomSound, volume * 0.6f, pitch * 1.1f);
        }

        if (slashNumber == 0) {
            world.playSound(location, Sound.ITEM_TRIDENT_RIPTIDE_1, 1.5f, 1.0f);
            world.spawnParticle(Particle.FLASH, location, 1);
        }

        if (slashNumber >= 10) {
            playFinalSlashEffect(player.getLocation(), target.getLocation());
        }

        if (slashNumber % 3 == 0) {
            world.spawnParticle(Particle.DAMAGE_INDICATOR, target.getLocation().add(0, 1, 0), 10, 0.5, 0.7, 0.5, 0.2);
        }
    }

    private Particle getRandomSlashParticle() {
        Particle[] particles = {
                Particle.CRIT,
                Particle.DAMAGE_INDICATOR,
                Particle.ENCHANTED_HIT,
                Particle.WAX_OFF,
                Particle.SOUL_FIRE_FLAME
        };
        return particles[(int) (Math.random() * particles.length)];
    }

    private void playFinalSlashEffect(Location playerLocation, Location targetLocation) {
        World world = playerLocation.getWorld();

        for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 10) {
            double x = Math.cos(angle) * 3.0;
            double z = Math.sin(angle) * 3.0;

            Location ringLoc = targetLocation.clone().add(x, 0.5, z);
            world.spawnParticle(Particle.FIREWORK, ringLoc, 3, 0, 0, 0, 0.1);
            world.spawnParticle(Particle.SWEEP_ATTACK, ringLoc, 2, 0, 0, 0, 0);
        }

        world.spawnParticle(Particle.EXPLOSION, targetLocation, 2, 0.7, 0.7, 0.7, 0);
        world.playSound(targetLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 1.3f);

        world.spawnParticle(Particle.TOTEM_OF_UNDYING, playerLocation.add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.5);
    }

    private void playActivationEffects(Location location) {
        World world = location.getWorld();
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, location.add(0, 1, 0), 30, 0.5, 1, 0.5, 0.3);
        world.spawnParticle(Particle.FLASH, location, 1);
        world.playSound(location, Sound.ENTITY_ILLUSIONER_PREPARE_MIRROR, 1.0f, 1.5f);
    }

    private double calculateSlashDamage(int slashNumber) {
        double baseDamage = 6.0;
        double multiplier = 1.0 + (slashNumber * 0.1);
        double randomBonus = 1.0 + (Math.random() * 0.25);
        return baseDamage * multiplier * randomBonus;
    }

    private void applyKnockback(LivingEntity target, Location from) {
        Vector direction = target.getLocation().toVector().subtract(from.toVector()).normalize();
        direction.setY(0.3);
        target.setVelocity(direction.multiply(1.5));
    }

    private void playTeleportEffects(Location location) {
        World world = location.getWorld();
        world.spawnParticle(Particle.PORTAL, location, 15, 0.4, 0.6, 0.4, 0.15);
        world.spawnParticle(Particle.REVERSE_PORTAL, location, 8, 0.3, 0.5, 0.3, 0.08);
        world.spawnParticle(Particle.ELECTRIC_SPARK, location, 5, 0.2, 0.4, 0.2, 0.05);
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
            message = "§6Blade Fury: §c" + (slashNumber * 10) + "%";
        } else {
            message = "§6YOU ARE THE STORM!";
        }

        caster.sendActionBar(message);

        if (slashNumber == 5) {
            caster.sendActionBar("§6★ §eHALFWAY! UNLEASH THE FURY! §6★");
        } else if (slashNumber == 10) {
            caster.sendActionBar("§6★ §4FINAL ASSAULT! ANNIHILATE! §6★");
        }
    }

    private void finishOmnislash(Player caster) {
        BukkitTask task = activeTasks.remove(caster);
        if (task != null) {
            task.cancel();
        }

        immunePlayers.remove(caster);
        caster.removePotionEffect(PotionEffectType.GLOWING);

        int totalTargets = availableTargets.getOrDefault(caster, new ArrayList<>()).size();
        availableTargets.remove(caster);

        caster.playSound(caster.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.5f, 1.0f);
        caster.sendActionBar("§6§lVICTORY! §eYou have mastered the blade!");

        playCompletionEffects(caster.getLocation());
    }

    private void playCompletionEffects(Location location) {
        World world = location.getWorld();

        world.spawnParticle(Particle.FIREWORK, location, 50, 1.0, 1.0, 1.0, 0.3);
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, location, 30, 0.8, 1.0, 0.8, 0.4);

        world.playSound(location, Sound.ENTITY_ENDER_DRAGON_DEATH, 0.8f, 1.8f);
        world.playSound(location, Sound.ENTITY_PLAYER_LEVELUP, 1.2f, 0.8f);
    }

    public void cancelOmnislash(Player caster) {
        BukkitTask task = activeTasks.remove(caster);
        if (task != null) {
            task.cancel();
        }

        immunePlayers.remove(caster);
        caster.removePotionEffect(PotionEffectType.GLOWING);

        availableTargets.remove(caster);
        caster.sendMessage("§cOmnislash cancelled");
    }

    public boolean isOmnislashActive(Player caster) {
        return activeTasks.containsKey(caster);
    }

    public boolean isPlayerImmune(Player player) {
        return immunePlayers.contains(player);
    }

    public String getOmnislashStatus(Player caster) {
        if (!isOmnislashActive(caster)) {
            return "§cNot active";
        }

        int targetsInRange = availableTargets.getOrDefault(caster, new ArrayList<>()).size();
        return "§aActive - §e" + targetsInRange + "§a targets in range";
    }
}