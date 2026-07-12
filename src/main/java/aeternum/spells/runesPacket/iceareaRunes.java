package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.RPGDamageble;
import aeternum.players.playerInfo;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class iceareaRunes {

    public static void onCast(Player caster){
        playerInfo player = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = player.getActiveRunes().get(ElementSpellsSelection.Spells.ICEAREA);

        switch (rune){
            case "default" -> { // обычная руна
                for (Entity entity : caster.getNearbyEntities(10,10,10)){
                    if(entity instanceof LivingEntity livingEntity){

                      ActiveMob activeMob = MobManager.getActiveMobs().get(livingEntity.getUniqueId());
                      int attackSpeed = activeMob.getAttackSpeed();
                      double originalSpeed = Objects.requireNonNull(livingEntity.getAttribute(Attribute.MOVEMENT_SPEED)).getValue();

                      activeMob.setAttackSpeed((int) (attackSpeed - (attackSpeed / 1.5D)));

                        Objects.requireNonNull(livingEntity.getAttribute(Attribute.MOVEMENT_SPEED)).setBaseValue(originalSpeed - (originalSpeed / 1.5D));

                        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                            if (entity.isValid()) {
                                livingEntity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(originalSpeed);
                                activeMob.setAttackSpeed(attackSpeed);
                            }
                        }, 200L);
                    }
                }
            }
            case "ice_slide" -> { // обычная руна
                for (Entity entity : caster.getLocation().getNearbyEntities(10, 10, 10)) {
                    if (entity instanceof LivingEntity livingEntity && entity != caster) {

                        entity.setGravity(false);

                        Vector direction = caster.getLocation().getDirection().normalize();
                        entity.setVelocity(direction.multiply(1.5).setY(0.1));
                    }
                }

                new BukkitRunnable() {
                    int ticks = 0;

                    @Override
                    public void run() {
                        if (ticks >= 200) { // 4 секунды
                            for (Entity entity : caster.getLocation().getNearbyEntities(15, 15, 15)) {
                                    entity.setGravity(true);
                            }
                            this.cancel();
                            return;
                        }

                        ticks += 2;
                        for (Entity entity : caster.getLocation().getNearbyEntities(15, 15, 15)) {

                                Vector currentVel = entity.getVelocity();
                                entity.setVelocity(new Vector(
                                        currentVel.getX() * 0.98,
                                        currentVel.getY() * 0.95,
                                        currentVel.getZ() * 0.98
                                ));
                        }
                    }
                }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);
            }
            case "heal" -> { //Обычная руна
                new BukkitRunnable() {
                    int ticks = 0;

                    @Override
                    public void run() {
                        if (ticks >= 200) { // 4 секунды

                            this.cancel();
                            return;
                        }
                        ticks +=10;
                        RPGDamageble.setHealth((Entity)player, (int) Math.min(Math.round((player.getHealth() + (player.getMaxHealth() * 0.05))), player.getMaxHealth()), null);
                    }
                }.runTaskTimer(Aeternum.getInstance(), 0L, 10L);
            }
        }
    }
}
