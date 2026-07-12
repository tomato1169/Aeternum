package aeternum.mobs;

import aeternum.Aeternum;
import aeternum.Quests.QuestBuilder;
import aeternum.WorldUtils;
import aeternum.enums.RaidType;
import aeternum.mob.*;
import aeternum.players.*;
import lombok.Getter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.data.type.Switch;
import org.bukkit.craftbukkit.CraftWorld;

import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.*;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class MobManager {

    @Getter
    private static final Map<UUID, ActiveMob> activeMobs = new ConcurrentHashMap<>();

    @Getter
    private static List<UUID> npcsForLobby = new ArrayList<>();


    public static Entity spawnNPC(Location loc, int id, boolean isLobby, Raids raid){
        ServerLevel world = ((CraftWorld) loc.getWorld()).getHandle();
        net.minecraft.world.entity.Entity nmsEntity = null;

        nmsEntity = new RPGHuman(world, id);

        nmsEntity.setPos(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        nmsEntity.setYRot(loc.getYaw());
        nmsEntity.setXRot(loc.getPitch());


        world.addFreshEntity(nmsEntity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        LivingEntity entity = (LivingEntity) nmsEntity.getBukkitEntity();
        entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
        if(isLobby){
            if (id != 1)
                npcsForLobby.add(nmsEntity.getBukkitEntity().getUniqueId());
        }else {
            raid.setNpc(nmsEntity.getBukkitEntity());
        }
        return nmsEntity.getBukkitEntity();
    }


    public static Entity spawnMob(int templateId, Location loc, int champion) {

        RPGMobContainer template = RPGMobContainer.getTemplate(templateId);
        if (template == null) {
            return null;
        }


        if (loc == null || loc.getWorld() == null) {
            return null;
        }

        ServerLevel world = ((CraftWorld) loc.getWorld()).getHandle();
        net.minecraft.world.entity.Entity nmsEntity = null;
        try {
            switch (template.getType()) {
                case "zombie" -> {
                    RPGZombie zombie = new RPGZombie(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template, loc, zombie, champion);
                    zombie.initialize(activeMob);
                    getActiveMobs().put(zombie.getUUID(), activeMob);
                    nmsEntity = zombie;
                }
                case "wolf" -> {
                    RPGWolf wolf = new RPGWolf(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template,  loc, wolf, champion);
                    wolf.initialize(activeMob);
                    getActiveMobs().put(wolf.getUUID(), activeMob);
                    nmsEntity = wolf;
                }
                case "bower" -> {
                    RPGBower bower = new RPGBower(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template, loc, bower, champion);
                    bower.initialize(activeMob);
                    getActiveMobs().put(bower.getUUID(), activeMob);
                    nmsEntity = bower;
                }
                case "spider" -> {
                    RPGSpider spider = new RPGSpider(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template, loc, spider, champion);
                    spider.initialize(activeMob);
                    getActiveMobs().put(spider.getUUID(), activeMob);
                    nmsEntity = spider;
                }
                case "golem" -> {
                    RPGGolem golem = new RPGGolem(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template,loc, golem, champion);
                    golem.initialize(activeMob);
                    getActiveMobs().put(golem.getUUID(), activeMob);
                    nmsEntity = golem;
                }
                case "chicken" -> {
                    RPGChicken chicken = new RPGChicken(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template,  loc, chicken , champion);
                    chicken.initialize(activeMob);
                    getActiveMobs().put(chicken .getUUID(), activeMob);
                    nmsEntity = chicken;
                }
                case "cow" -> {
                    RPGCow cow = new RPGCow(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template, loc, cow , champion);
                    cow.initialize(activeMob);
                    getActiveMobs().put(cow .getUUID(), activeMob);
                    nmsEntity = cow;
                }

                case "pig" -> {
                    RPGPig pig = new RPGPig(world, templateId, loc);
                    ActiveMob activeMob = new ActiveMob(template, loc, pig , champion);
                    pig.initialize(activeMob);
                    getActiveMobs().put(pig .getUUID(), activeMob);
                    nmsEntity = pig;
                }

                default -> throw new IllegalStateException("Unexpected value: " + template.getType());
            }

            if (nmsEntity != null) {

                nmsEntity.setPos(loc.getX(), loc.getY(), loc.getZ());
                nmsEntity.setYRot(loc.getYaw());
                nmsEntity.setXRot(loc.getPitch());

                world.addFreshEntity(nmsEntity, CreatureSpawnEvent.SpawnReason.CUSTOM);
                LivingEntity entity = (LivingEntity) nmsEntity.getBukkitEntity();
                entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
                return nmsEntity.getBukkitEntity();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        throw new IllegalArgumentException("Неизвестный тип моба: " + template.getType());
    }


    public static void setStan(LivingEntity entity, int stanSecond){
        if (entity == null || entity.isDead()) {
            return;
        }


        ActiveMob mobInfo = activeMobs.get(entity.getUniqueId());
        if (mobInfo == null) {
            return;
        }
        mobInfo.getDebuffs().put("stan", System.currentTimeMillis() + (1000L * stanSecond));

        double originalSpeed = Objects.requireNonNull(entity.getAttribute(Attribute.MOVEMENT_SPEED)).getValue();
        entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
        int attackSpeed = mobInfo.getAttackSpeed();
        int damage = mobInfo.getCurrentAttack();
        mobInfo.setAttackSpeed(10000000);
        mobInfo.setCurrentAttack(0);
        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
            if (entity.isValid()) {
                entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(originalSpeed);
                mobInfo.setAttackSpeed(attackSpeed);
                mobInfo.setCurrentAttack(damage);
            }
        }, 20L * stanSecond);
    }

    public static void damageMob(LivingEntity entity, int damage, Entity damager, boolean isBow) {
        if (entity == null) {
            return;
        }

        ActiveMob mobInfo = activeMobs.get(entity.getUniqueId());
        if (mobInfo == null) {
            return;
        }


        int health = mobInfo.getCurrentHealth();

        if (((Creature)entity).getTarget() == null)
            customTarget(entity, damager);

        int newHealth = health - damage;
        setHealth((Entity)entity, newHealth);
        entity.damage(0.0D);

        WorldUtils.damageParticle(entity.getLocation());


        if (damager instanceof Player player) {
            mobInfo.getAttackers().merge(player, damage, Integer::sum);
        }

        //
        // ScriptsCheck.ScriptsOnDamaged(entity, damager, damage, isBow);

        if (newHealth <= 0) {
            handleMobDeath((LivingEntity) entity, damager);
            return;
        }

        updateTargetCount((LivingEntity) entity, mobInfo, damager);
    }

    private static void updateTargetCount(LivingEntity entity, ActiveMob activeMob, Entity damager) {
        int targetCount = activeMob.getTargetCount();
        if (entity instanceof Mob mob && mob.getTarget() == damager) {
            activeMob.setTargetCount(0);
        } else {
            activeMob.setTargetCount(targetCount + 1);
        }

        if (targetCount >= 10) {
            customTarget((Entity) entity, damager);
            activeMob.setTargetCount(0);
        }
    }

    public static void setHealth(Entity e, int health) {
        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());
        health = Math.min(health, mobInfo.getCurrentMaxHealth());
        mobInfo.setCurrentHealth(health);
        setName(e);
    }

    public static void setMaxHealth(Entity e, int health) {
        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());
        mobInfo.setCurrentHealth(health);
        setName(e);
    }

    public static void setName(Entity e) {
            e.setCustomName(getFullName(e));
    }

    private static void handleMobDeath(LivingEntity entity, Entity damager) {
        entity.setHealth(0);
        ActiveMob mob = activeMobs.get(entity.getUniqueId());
        playerInfo player = PlayerManager.getInstance().getPlayer(damager.getName());
        if (player.getKilledMobs().containsKey(mob.getTemplate().getId())){
            player.getKilledMobs().merge(mob.getTemplate().getId(), 1, Integer::sum);
            checkMob(player, mob);
        }
        // ScriptsCheck.ScriptsOnDeath(entity, damager);
        customRemove((Entity) entity);
    }

    private static void checkMob(playerInfo player, ActiveMob mob){
        Map<Integer, Integer> playerActiveQuests = player.getQuests();

        for (Map.Entry<Integer, Integer> questEntry : playerActiveQuests.entrySet()) {
            int questId = questEntry.getKey();
            int questStatus = questEntry.getValue();
            if(questStatus != 1){
                continue;
            }

            QuestBuilder currentQuest = QuestBuilder.quests.get(questId);
            if (currentQuest == null) {
                continue;
            }

            Map<Integer, Integer> requiredMobsForQuest = currentQuest.getMobs();
            if (requiredMobsForQuest != null && requiredMobsForQuest.containsKey(mob.getTemplate().getId())) {
                int currentKilledCount = player.getKilledMobs().get(mob.getTemplate().getId());
                int requiredCount = requiredMobsForQuest.get(mob.getTemplate().getId());

                String color = currentKilledCount >= requiredCount ? "§a" : "§4";
                player.getPlayer().sendMessage("§7Прогресс квеста '" + currentQuest.getName() + "':");
                player.getPlayer().sendMessage("§7   " + mob.getTemplate().getName() + ": " + color + currentKilledCount + "/" + requiredCount);
                if(currentKilledCount >= requiredCount){
                    questsPlayer.isCompleted(player);
                }
            }
        }
    }

    public static void customRemove(Entity e) {
        MobManager.getActiveMobs().remove(e.getUniqueId());
        e.remove();
    }
    public static void addHealth(Entity e, int health) {
        ActiveMob activeMob = activeMobs.get(e.getUniqueId());
        health = activeMob.getCurrentHealth() + health;
        setHealth(e, health);
    }

    public static void customTarget(Entity e, Entity target) {
        Bukkit.getLogger().info("1");
        if (!(e instanceof Mob mob)) {
            Bukkit.getLogger().info("2");
            return;
        }
        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());

        if (mobInfo.getVisibleTo() == null) {
            Bukkit.getLogger().info("2");
                mob.setTarget((LivingEntity) target);
        } else if (target == null) {
            mob.setTarget(null);
        } else {
            Bukkit.getLogger().info("3");
            mob.setTarget((LivingEntity) target);
        }

        if (mobInfo.getCurrentHealth() == mobInfo.getCurrentMaxHealth()) {
            Bukkit.getLogger().info("4");
            mobInfo.setLastAttackTime(System.currentTimeMillis());
        }

        mobInfo.setTargetCount(17);
    }


    public static String getFullName(Entity e) {
        if (e == null) return "§cInvalid Entity";

        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());
        if (mobInfo == null || mobInfo.getTemplate() == null) {
            return "§7Uninitialized Mob";
        }

        return String.format("%s [Lvl. %d] %s%s §a(%.0f%%)",
                getBlood(e),
                mobInfo.getTemplate().getLvl(),
                mobInfo.getTemplate().getName(),
                getChampionName(e),
                getPercentHealth(e)
        );
    }

    public static String getBlood(Entity e) {
        if (e == null) return "";

        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());
        if (mobInfo == null || mobInfo.getTemplate() == null) {
            return "";
        }

        return mobInfo.getTemplate().getBlackBlood() == 1 ? "§8⚎ " : "";
    }

    public static double getPercentHealth(Entity e) {
        if (e == null) return 0.0;

        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());
        if (mobInfo == null) {
            return 0.0;
        }

        if (mobInfo.getCurrentHealth() == mobInfo.getCurrentMaxHealth()) {
            return 100.0;
        }

        return (double) mobInfo.getCurrentHealth() / mobInfo.getCurrentMaxHealth() * 100;
    }
    public static String getChampionName(Entity e) {
        if (e == null) return "";

        ActiveMob mobInfo = activeMobs.get(e.getUniqueId());
        if (mobInfo == null) return "";

        int champion = mobInfo.getChampion();
        return champion > 1 ? " §eX" + champion : "";
    }


    public static String getColoredPercentHealth(int percent) {
        if (percent >= 66)
            return "§a" + percent;
        if (percent >= 33)
            return "§e" + percent;
        return "§c" + percent;
    }

    public static Player getTarget(Entity e) {
        if (!(((Creature)e).getTarget() instanceof Player))
            return null;
        return (Player)((Creature)e).getTarget();
    }


}
