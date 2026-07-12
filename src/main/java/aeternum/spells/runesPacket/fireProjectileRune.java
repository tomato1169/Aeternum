package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.RPGDamageble;
import aeternum.players.playerInfo;
import aeternum.spells.enums.*;
import aeternum.spells.runesStats.fireRunesForProjectile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class fireProjectileRune {


    public static void defaultBurnExplosionDivisionRunes(Player caster, Location location, Entity entity) throws SQLException {
        playerInfo player = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = player.getActiveRunes().get(ElementSpellsSelection.Spells.FIREBALL);
        switch (rune){
            case "area", "default", "burn" -> {
                int duration = 0;
                double damage = 0;
                boolean areaEffect = rune.equals("area");

                if (rune.equals("burn")) {
                    duration = 120; // 6 секунд
                    damage = 2;
                } else {
                    duration = 60;  // 3 секунды
                    damage = 2;
                }

                List<Entity> targets = areaEffect ?
                        location.getNearbyEntities(5, 5, 5).stream()
                                .filter(ent -> ent != caster && ent instanceof LivingEntity)
                                .toList() :
                        (entity instanceof LivingEntity ? Collections.singletonList(entity) : Collections.emptyList());

                // Применяем эффект ко всем целям
                for (Entity target : targets) {
                    applyBurnEffect(target, caster, duration, damage);
                }
            }
            case "fastcast" -> {
                int damage = 10;
                int cd = 5;
            }
            case "explosion" -> {
                location.createExplosion(3,false,false);
                for(Entity ent : location.getNearbyEntities(5,5,5)){
                    if(ent instanceof LivingEntity livingEntity){
                        MobManager.damageMob(livingEntity, 50,caster,false);
                    }
                }
            }
        }
    }

    private static void applyBurnEffect(Entity target, Player caster, int durationTicks, double damage) {
        new BukkitRunnable() {
            private int tick = 0;

            @Override
            public void run() {
                if (target == null || !target.isValid() || !(target instanceof LivingEntity livingEntity)) {
                    cancel();
                    return;
                }
                fireEffect.spawnBurnParticles(target.getLocation(), caster);

                if (tick % 10 == 0) {
                    if (target.getType() == EntityType.PLAYER) {
                        RPGDamageble.damage(target, (int) damage, null, caster.getName());
                    } else {
                        MobManager.damageMob(livingEntity, (int) damage, caster, false);
                    }
                }
                tick++;
                if (tick >= durationTicks) {
                    cancel();
                }
            }
        }.runTaskTimer(Aeternum.getInstance(), 0L, 1L);
    }
}
