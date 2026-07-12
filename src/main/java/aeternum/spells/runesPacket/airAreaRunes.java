package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.spells.enums.airEffect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class airAreaRunes
{
    public static void defaultBorderRandomRepulsionRunes(Player caster) {

        playerInfo player = PlayerManager.getInstance().getPlayer(caster.getName());
        String rune = player.getActiveRunes().get(ElementSpellsSelection.Spells.AIRAREA);
        Location center = caster.getLocation();
        switch (rune){
            case "default" -> { // Притягивает мобов к центру.
                airEffect.playVortexEffect(center, 10, caster);

                for(Entity entity : caster.getNearbyEntities(10,10,10)){
                    if(entity instanceof LivingEntity livingEntity && entity != caster){
                        Vector direction = center.toVector().subtract(livingEntity.getLocation().toVector()).normalize();
                        livingEntity.setVelocity(direction.multiply(3).setY(0.75));
                        MobManager.damageMob(livingEntity, 10, caster, false);
                        // Эффекты на мобе
                        airEffect.playMobPullEffects(livingEntity, caster);
                    }
                }
            }
            case "border" -> new BukkitRunnable() { //Создает барьер на границах области
                int ticks = 0;
                final double radius = 10.0;
                final double borderWidth = 1.0;

                @Override
                public void run() {
                    // Визуальный эффект границы
                    if (ticks % 20 == 0) { // Каждую секунду
                        airEffect.playBorderEffect(center, radius, caster);
                    }

                    for(Entity entity : caster.getNearbyEntities(radius + 2, radius + 2, radius + 2)){
                        if(entity instanceof LivingEntity livingEntity && entity != caster){
                            double distance = livingEntity.getLocation().distance(center);

                            if (distance >= (radius - borderWidth)) {

                                Vector toCenter = center.toVector().subtract(livingEntity.getLocation().toVector()).normalize();

                                double force = 2.0 + ((distance - (radius - borderWidth)) / borderWidth) * 3.0;

                                livingEntity.setVelocity(toCenter.multiply(force).setY(0.3));

                                if (distance >= radius) {
                                    MobManager.damageMob(livingEntity, 5, caster, false);
                                }

                                airEffect.playMobPullEffects(livingEntity, caster);
                            }
                        }
                    }

                    if (ticks >= 200) {
                        this.cancel();
                        return;
                    }
                    ticks += 2;
                }
            }.runTaskTimer(Aeternum.getInstance(), 0L, 2L);


            case "repulsion" -> { //Рассталкивает мобов
                airEffect.playVortexEffect(center, 10, caster);

                for(Entity entity : caster.getNearbyEntities(10,10,10)){
                    if(entity instanceof LivingEntity livingEntity && entity != caster){
                        Vector direction = livingEntity.getLocation().toVector()
                                .subtract(center.toVector())
                                .normalize();

                        livingEntity.setVelocity(direction.multiply(3).setY(0.75));
                        MobManager.damageMob(livingEntity, 8, caster, false);
                        airEffect.playMobPullEffects(livingEntity, caster);
                    }
                }
            }

            case "randomPosition" -> new BukkitRunnable() { //Рандомно тепает в области
                int ticks = 0;
                @Override
                public void run() {
                    for(Entity entity : caster.getNearbyEntities(10,10,10)){
                        if(entity instanceof LivingEntity livingEntity && entity != caster){
                            double angle = Math.random() * Math.PI * 2;
                            double power = 1.5 + Math.random() * 1.5;
                            Vector randomDir = new Vector(
                                    Math.cos(angle) * power,
                                    Math.random() * 0.8 + 0.2,
                                    Math.sin(angle) * power
                            );

                            livingEntity.setVelocity(randomDir);
                            MobManager.damageMob(livingEntity, 8, caster, false); // Добавил урон
                            airEffect.playMobPullEffects(livingEntity, caster);
                        }
                    }

                    if (ticks >= 200) {
                        this.cancel();
                        return;
                    }
                    ticks += 10;
                }
            }.runTaskTimer(Aeternum.getInstance(), 0L, 10L);

        }


    }

}
