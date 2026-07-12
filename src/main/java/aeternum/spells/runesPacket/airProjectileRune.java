package aeternum.spells.runesPacket;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.mobs.MobManager;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import aeternum.spells.MagicProjectile;
import aeternum.spells.SpellManager;
import aeternum.spells.enums.airEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class airProjectileRune {

    public static void onHit(Player caster, Entity entity, String rune, int damage) {
        playerInfo player = PlayerManager.getInstance().getPlayer(caster.getName());

        switch (rune) {
            case "default" -> {
                if(entity != null && entity.getLocation().distance(player.getTargetAtAirBall().get("centrepoint")) > 3.0){

                    Location centrepoint = player.getTargetAtAirBall().get("centrepoint");
                    Location startpoint = player.getTargetAtAirBall().get("startpoint");

                    Vector flightDirection = centrepoint.toVector()
                            .subtract(startpoint.toVector())
                            .normalize();

                    Location entityloc = entity.getLocation().add(0,1.5,0);
                    Location pointBehindEntity = entityloc.add(flightDirection.multiply(0.5));

                    damage = (int) (damage - (damage * 0.1));
                    throughAll(caster, pointBehindEntity, player.getTargetAtAirBall().get("centrepoint"), damage);
                }
            }
            case "noDecrease" -> {
                if(entity != null && entity.getLocation().distance(player.getTargetAtAirBall().get("centrepoint")) > 3.0){
                    Location centrepoint = player.getTargetAtAirBall().get("centrepoint");
                    Location startpoint = player.getTargetAtAirBall().get("startpoint");

                    Vector flightDirection = centrepoint.toVector()
                            .subtract(startpoint.toVector())
                            .normalize();

                    Location entityloc = entity.getLocation().add(0,1.5,0);
                    Location pointBehindEntity = entityloc.add(flightDirection.multiply(0.5));

                    throughAll(caster, pointBehindEntity, player.getTargetAtAirBall().get("centrepoint"), damage);
                }
            }
            case "tossing" -> {
                if(entity != null){
                    entity.setVelocity(new Vector(0, 1, 0));
                }
            }

        }
    }

    private static Location getPointBehindOnLine(Location entityLoc, Location lineStart,
                                                 Location lineEnd, double distanceBehind) {

        Vector lineDir = lineEnd.toVector().subtract(lineStart.toVector()).normalize();

        Vector toEntity = entityLoc.toVector().subtract(lineStart.toVector());
        double t = toEntity.dot(lineDir);

        Location closestPoint = lineStart.clone().add(lineDir.multiply(t));

        return closestPoint.clone().add(lineDir.multiply(distanceBehind));
    }

    public static void onCast(Player caster, String rune, int damage) {
        switch (rune) {
            case "threeCharges" -> spawnMulti(caster, damage);

        }
    }

    public static void spawnMulti(Player caster, int damage){
        if(damage == 10) return;
        Location eyeLoc = caster.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Vector perpendicular = new Vector(-direction.getZ(), 0, direction.getX()).normalize();

        double angle = Math.toRadians(45);

        Vector leftDir = direction.clone().multiply(Math.cos(angle))
                .add(perpendicular.clone().multiply(Math.sin(angle)));
        Location leftPoint = eyeLoc.clone().add(leftDir.multiply(50));

        Vector rightDir = direction.clone().multiply(Math.cos(angle))
                .subtract(perpendicular.clone().multiply(Math.sin(angle)));
        Location rightPoint = eyeLoc.clone().add(rightDir.multiply(50));
        castSecondaryairball(caster, caster.getLocation(), leftPoint, damage / 2);
        castSecondaryairball(caster, caster.getLocation(), rightPoint, damage / 2);
    }

    public static void castSecondaryairball(Player caster, Location startLoc, Location target, int damage){
        MagicProjectile projectile = new MagicProjectile(
                caster, startLoc, "airball", "threeCharges", damage, Particle.CLOUD
        );
        projectile.launch(target, "airball", false);
    }

    public static void throughAll(Player caster, Location locStart, Location target, int damage){
        SpellManager.castAirBall(caster, locStart, target, damage, "centrepoint");
    }

}
