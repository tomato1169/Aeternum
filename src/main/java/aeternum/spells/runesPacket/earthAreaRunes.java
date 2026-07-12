package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.spells.enums.Earth;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Slab;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class earthAreaRunes {

    public static void defaultBorderRandomRepulsionRunes(Player caster) {
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = playerInfo.getActiveRunes().get(ElementSpellsSelection.Spells.EARTHSPIKE);
        switch (rune){
            case "default" -> castEarthWave(caster, 10, 1, false);

            case "damageup" -> castEarthWave(caster, 13, 1, false);

            case "wide" -> castEarthWave(caster, 10, 3, false);

            case "guided" -> castEarthWave(caster, 10, 1, true);

        }
    }



    public static void castEarthWave(Player caster, int damage, int width, boolean guided) {
        Location start = caster.getLocation();
        Vector direction = start.getDirection().setY(0).normalize();

        new BukkitRunnable() {
            // Для guided
            Location targetLocation = null;
            Location currentSpikePosition = start.clone().add(direction.clone().multiply(2));
            final double moveSpeed = 0.5;
            final double maxDistance = 15.0;
            int ticks = 0;

            @Override
            public void run() {
                if (!caster.isOnline() || caster.isDead()) {
                    this.cancel();
                    return;
                }

                if (guided) {
                    // GUIDED РЕЖИМ - движение к точке перед блоком, на который смотрит игрок
                    if (ticks >= 200) {
                        this.cancel();
                        return;
                    }

                    Location eyeLocation = caster.getEyeLocation();
                    Vector lookDirection = eyeLocation.getDirection();

                    double maxDistanceTrace = 30.0;
                    Location newTarget = null;

                    for (double d = 0; d <= maxDistanceTrace; d += 0.5) {
                        Location checkLoc = eyeLocation.clone().add(lookDirection.clone().multiply(d));
                        Block block = checkLoc.getBlock();


                        if (!block.getType().isAir() && block.getType().isSolid()) {
                            newTarget = eyeLocation.clone().add(lookDirection.clone().multiply(Math.max(0.1, d - 0.5)));
                            break;
                        }
                    }

                    if (newTarget == null) {
                        newTarget = eyeLocation.clone().add(lookDirection.clone().multiply(10));
                    }

                    for (int y = 0; y >= -5; y--) {
                        Location groundCheck = newTarget.clone().add(0, y, 0);
                        if (groundCheck.getBlock().getType().isSolid()) {
                            newTarget.setY(groundCheck.getY() + 1.0); // На 1 блок выше земли
                            break;
                        }
                    }

                    if (targetLocation == null ||
                            targetLocation.distance(newTarget) > 0.5) {
                        targetLocation = newTarget;
                    }

                    Vector toTarget = targetLocation.clone().subtract(currentSpikePosition).toVector();
                    double distanceToTarget = currentSpikePosition.distance(targetLocation);

                    if (distanceToTarget < 0.5) {
                        createSpikeAtLocation(currentSpikePosition, caster, damage, width, guided);
                        ticks++;
                        return;
                    }

                    if (toTarget.length() > 0) {
                        toTarget.normalize();

                        double moveDistance = Math.min(moveSpeed, distanceToTarget);
                        Vector moveVector = toTarget.clone().multiply(moveDistance);

                        currentSpikePosition.add(moveVector);

                        double distanceFromCaster = currentSpikePosition.distance(caster.getLocation());
                        if (distanceFromCaster > maxDistance) {
                            currentSpikePosition = caster.getLocation().clone()
                                    .add(caster.getLocation().getDirection().multiply(2));
                        }

                        createSpikeAtLocation(currentSpikePosition.clone(), caster, damage, width, guided);
                    }

                    ticks++;

                } else {
                    double distance = 2.0 + (ticks * 1.0);
                    final double maxDistance = 10.0;
                    double currentHeight = 0;
                    Vector currentDirection = direction.clone();

                    if (distance >= maxDistance) {
                        this.cancel();
                        return;
                    }

                    if (ticks >= 25) {
                        this.cancel();
                        return;
                    }

                    Location currentPos = start.clone()
                            .add(currentDirection.clone().multiply(distance))
                            .add(0, currentHeight, 0);

                    Block currentBlock = currentPos.getBlock();
                    Block currentGround = currentPos.clone().subtract(0, 1, 0).getBlock();

                    boolean canContinue = true;

                    if (currentBlock.getType().isSolid()) {
                        currentHeight += 1;
                        currentPos.add(0, 1, 0);
                        createSpikeAtLocation(currentPos, caster, damage, width, guided);
                    } else if (!currentGround.getType().isSolid()) {
                        currentHeight -= 1;
                        currentPos.subtract(0, 1, 0);
                        createSpikeAtLocation(currentPos, caster, damage, width, guided);
                    } else {
                        createSpikeAtLocation(currentPos, caster, damage, width, guided);
                    }

                    if (canContinue && distance + 1 <= maxDistance) {
                        Location nextPos = start.clone()
                                .add(currentDirection.clone().multiply(distance + 1))
                                .add(0, currentHeight, 0);

                        Block nextBlock = nextPos.getBlock();
                        Block nextGround = nextPos.clone().subtract(0, 1, 0).getBlock();

                        if (nextBlock.getType().isSolid() && nextPos.clone().add(0, 1, 0).getBlock().getType().isSolid()) {
                            caster.sendMessage("§cШип остановлен: препятствие высотой 2 блока!");
                            canContinue = false;
                        } else if (!nextGround.getType().isSolid() && !nextPos.clone().subtract(0, 2, 0).getBlock().getType().isSolid()) {
                            caster.sendMessage("§cШип остановлен: пропасть глубиной 2 блока!");
                            canContinue = false;
                        }
                    }

                    if (canContinue) {
                        ticks++;
                    } else {
                        this.cancel();
                    }
                }
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }

    private static void createSpikeAtLocation(Location center, Player caster, int damage, int width, boolean wide) {
        if (width == 3) {

            spawnSpikeBlock(center, caster, damage, false);


            Vector direction = caster.getLocation().getDirection().setY(0).normalize();
            Vector perpendicular = new Vector(-direction.getZ(), 0, direction.getX()).normalize();


            Location leftSlab = center.clone().add(perpendicular.clone().multiply(1));
            spawnSpikeBlock(leftSlab, caster, damage, true);


            Location rightSlab = center.clone().add(perpendicular.clone().multiply(-1));
            spawnSpikeBlock(rightSlab, caster, damage, true);

            caster.getWorld().spawnParticle(Particle.BLOCK, center, 10,
                    Material.STONE.createBlockData());
        } else {

            spawnSpikeBlock(center, caster, damage, false);


        }
    }

    private static void spawnSpikeBlock(Location location, Player caster, int damage, boolean isSlab) {
        Block block = location.getBlock();
        Material originalType = block.getType();

        if (originalType != Material.AIR && originalType != Material.CAVE_AIR &&
                originalType != Material.VOID_AIR) {
            return;
        }

        if (isSlab) {
            block.setType(Material.STONE_SLAB);
            // Делаем плиту верхней
            Slab slab = (Slab) block.getBlockData();
            slab.setType(Slab.Type.BOTTOM);
            block.setBlockData(slab);
        } else {
            block.setType(Material.STONE);
        }

        for (Entity entity : location.getNearbyEntities(0.75, 1.5, 0.75)) {
            if (entity instanceof LivingEntity livingEntity && entity != caster) {
                    MobManager.damageMob(livingEntity, damage, caster, false);

                caster.getWorld().spawnParticle(Particle.CRIT, entity.getLocation(), 5, 0.3, 0.5, 0.3, 0);
            }
        }

        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
            Material currentType = block.getType();
            if (currentType == Material.STONE || currentType == Material.STONE_SLAB) {
                block.setType(originalType);
            }
        }, 20L);
    }



}
