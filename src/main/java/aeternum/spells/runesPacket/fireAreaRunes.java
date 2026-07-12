package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.RPGDamageble;
import aeternum.players.playerInfo;
import aeternum.spells.enums.airEffect;
import aeternum.spells.enums.fireEffect;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class fireAreaRunes
{

    public static void defaultBorderRandomRepulsionRunes(Player caster) {
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = playerInfo.getActiveRunes().get(ElementSpellsSelection.Spells.FIREAREA);
        Location start = caster.getLocation();
        switch (rune){
            case "default" -> fireEffect.createFireWallEffect(caster);
            case "burnwall" -> burnWall(caster);
            case "explosion" -> spawnGaussianExplosions(caster);
            case "firelabyrinth" -> createFireLabyrinth(caster);
            case "widefirewall" -> createWideFireWall(caster);

        }
    }


    public static void damageFire(Player caster, Entity entity, int damageMob, int damagePlayer){
        if(entity.getType() == EntityType.PLAYER){
            RPGDamageble.damage(entity, damagePlayer, null,null);
        }else {
            MobManager.damageMob((LivingEntity) entity, damageMob, caster, false);
        }
    }

    private static List<Location> onWall(Player caster){
        List<Location> locationList = new ArrayList<>();
        Location playerLocation = caster.getLocation();
        Vector direction = playerLocation.getDirection();
        Vector horizontalDirection = new Vector(direction.getX(), 0, direction.getZ()).normalize();
        Vector perpendicular = new Vector(-horizontalDirection.getZ(), 0, horizontalDirection.getX()).normalize();

        Location centerPoint = playerLocation.clone().add(horizontalDirection.multiply(2));
        centerPoint.setY(playerLocation.getY());

        for (int i = -3; i <= 3; i++) {
            Location blockLocation = centerPoint.clone().add(perpendicular.clone().multiply(i));
            locationList.add(blockLocation);
        }
        return locationList;
    }

    private static void createFireLabyrinth(Player caster) {
        Location start = caster.getLocation();
        Vector direction = start.getDirection().setY(0).normalize();
        Vector perpendicular = new Vector(-direction.getZ(), 0, direction.getX()).normalize();

        Location center = start.clone();
        World world = start.getWorld();

        world.playSound(start, Sound.BLOCK_FIRE_EXTINGUISH, 0.7f, 0.8f);

        List<Location> fireBlocks = new ArrayList<>();

        for(int i = -4; i <= 4; i +=2){
            for(int j = -4; j <= 4; j += 2){
                fireBlocks.add(center.clone().add(i, 0, j));
            }
        }

        int totalBlocks = fireBlocks.size();
        caster.sendMessage("§6Создан лабиринт: §e" + totalBlocks + "§6 огненных блоков (7x7)");

        new BukkitRunnable() {
            int ticks = 0;
            final int animationDuration = 300;
            final int blocksPerTick = 5;

            @Override
            public void run() {
                if (ticks >= animationDuration) {
                    caster.sendMessage("§cЛабиринт исчез");
                    this.cancel();
                    return;
                }
                int startIndex = (ticks * blocksPerTick) % totalBlocks;

                for (int i = 0; i < blocksPerTick; i++) {
                    int index = (startIndex + i) % totalBlocks;
                    if (index < totalBlocks) {
                        Location fireLoc = fireBlocks.get(index);
                        fireEffect.createDenseFireColumn(fireLoc, caster);
                        if (ticks % 3 == 0) {
                            fireEffect.createColumnOutline(fireLoc, caster);
                        }
                    }
                }

                if (ticks % 10 == 0) {
                    for (int i = ticks % 4; i < totalBlocks; i += 4) {
                        Location fireLoc = fireBlocks.get(i);

                        for (Entity entity : world.getNearbyEntities(fireLoc, 0.5, 1.0, 0.5)) {
                            if (entity instanceof LivingEntity living && !entity.equals(caster)) {
                                damageFire(caster, living, 20, 10);
                            }
                        }
                    }
                }

                if (ticks % 60 == 0) {
                    world.playSound(center, Sound.BLOCK_FIRE_AMBIENT, 0.3f, 1.0f);
                }
                ticks++;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
    }


    private static void createWideFireWall(Player caster) {
        Location playerLocation = caster.getLocation();
        Vector direction = playerLocation.getDirection().setY(0).normalize();
        Vector perpendicular = new Vector(-direction.getZ(), 0, direction.getX()).normalize();

        Location centerPoint = playerLocation.clone().add(direction.multiply(2));
        centerPoint.setY(playerLocation.getY());

        int length = 7;
        int width = 3;
        int height = 1;
        int duration = 150;
        int damage = 2;

        for (int w = -width/2; w <= width/2; w++) {
            for (int i = -length/2; i <= length/2; i++) {
                for (int h = 0; h < height; h++) {
                    final Location blockLocation = centerPoint.clone()
                            .add(perpendicular.clone().multiply(i))
                            .add(direction.clone().multiply(w * 0.5))
                            .add(0, h, 0);

                    new BukkitRunnable() {
                        int ticks = 0;
                        @Override
                        public void run() {

                                fireEffect.createDenseFireColumn(blockLocation, caster);

                                if (ticks % 3 == 0) {
                                    fireEffect.createColumnOutline(blockLocation, caster);
                                }

                                if (ticks % 40 == 0) {
                                    caster.playSound(blockLocation, Sound.BLOCK_FIRE_AMBIENT, 0.3f, 0.9f);
                                }

                           caster.playEffect(blockLocation, Effect.FIREWORK_SHOOT, 0);

                            if(ticks % 10 == 0){
                                for (Entity entity : blockLocation.getWorld().getNearbyEntities(blockLocation, 0.6, 1, 0.6)) {
                                    if (entity instanceof LivingEntity living && entity != caster) {
                                        damageFire(caster, living, 10,5);
                                    }
                                }
                            }

                            if (ticks >= duration) {
                                this.cancel();
                                return;
                            }
                            ticks += 2;
                        }
                    }.runTaskTimer(Aeternum.getInstance(), w * 5L, 2L); // Смещение по времени для эффекта волны
                }
            }
        }
    }


    private static void burnWall(Player caster){
        Location start = caster.getLocation();
        fireEffect.createFireWallEffect(caster);
        List<Entity> entityList = new ArrayList<>();
        List<Location> locationList = onWall(caster);
        Long duration = System.currentTimeMillis() + 10000L;
        new BukkitRunnable(){
            @Override
            public void run(){
                for(Location loc : locationList){
                    for(Entity entity : loc.getNearbyEntities(1.5,1.5,1.5)){
                        if(entity instanceof LivingEntity living && !entityList.equals(entity) && entity != caster){
                            new BukkitRunnable() {
                                private int tick = 0;

                                @Override
                                public void run() {
                                    fireEffect.spawnBurnParticles(entity.getLocation(), caster);

                                    if (tick % 10 == 0) {
                                        damageFire(caster, living, 10,5);
                                    }
                                    tick += 2;

                                    if (tick >= 200L || System.currentTimeMillis() >= duration) {
                                        entityList.clear();
                                        locationList.clear();
                                        cancel();
                                    }
                                }
                            }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
                            entityList.add(entity);
                        }
                    }
                }
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
    }

    private static void spawnGaussianExplosions(Player caster) {
        Location center = caster.getLocation();
        new BukkitRunnable() {
            int ticks = 0;
            final Random random = new Random();
            final double radius = 10.0;
            @Override
            public void run() {
                if (ticks >= 200) {
                    this.cancel();
                    return;
                }

                for(int i = 0; i < 5; i++) {
                    double x = random.nextGaussian() * (radius / 2);
                    double z = random.nextGaussian() * (radius / 2);

                    double distance = Math.sqrt(x*x + z*z);
                    if (distance > radius) {
                        x = (x / distance) * radius;
                        z = (z / distance) * radius;
                    }

                    Location explosionLoc = center.clone().add(x, 1, z);

                    fireEffect.createMagicExplosion(explosionLoc, 1.5D, caster);
                    for(Entity entity : explosionLoc.getNearbyEntities(2,2,2)){
                        if(entity instanceof LivingEntity living && entity != caster)
                            damageFire(caster, living, 7,5);
                    }
                }
                ticks += 10;
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 10L);
    }
}
