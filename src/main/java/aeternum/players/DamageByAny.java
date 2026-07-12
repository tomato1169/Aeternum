package aeternum.players;

import aeternum.WorldUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.EnumSet;
import java.util.Set;

public class DamageByAny implements Listener
{

    @EventHandler
    public void playerByAny(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player player)) {
            return;
        }
        EntityDamageEvent.DamageCause cause = e.getCause();

        if (!player.isOnline()) {
            return;
        }

        Set<EntityDamageEvent.DamageCause> allowedCauses = EnumSet.of(
                EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                EntityDamageEvent.DamageCause.PROJECTILE,
                EntityDamageEvent.DamageCause.CUSTOM,
                EntityDamageEvent.DamageCause.BLOCK_EXPLOSION,
                EntityDamageEvent.DamageCause.CONTACT,
                EntityDamageEvent.DamageCause.STARVATION,
                EntityDamageEvent.DamageCause.LIGHTNING
        );

        if (cause == EntityDamageEvent.DamageCause.POISON) {
            e.setCancelled(true);
            return;
        }

        if (allowedCauses.contains(cause)) {
            return;
        }

        player.setMaximumNoDamageTicks(0);
        player.setNoDamageTicks(0);

        playerInfo p = PlayerManager.getInstance().getPlayer(player.getName());
        if (p == null) {
            return;
        }

        switch (cause) {
            case FALL:
            case FIRE:
            case FIRE_TICK:
            case HOT_FLOOR:
            case LAVA:
                RPGDamageble.damage(e.getEntity(), (int) (e.getDamage() / 20.0 * p.getMaxHealth()), null, null);
                break;
            case DROWNING:
                RPGDamageble.damage(e.getEntity(), (int)(p.getMaxHealth() * 0.3), null, null);
                break;

            case SUFFOCATION:
                RPGDamageble.damage(e.getEntity(), p.getMaxHealth(), null, null);
                break;
        }

        ActionBar.actionbar(player, 0, null);
        e.setDamage(0.1D);
        WorldUtils.damageParticle(player.getLocation());
    }

}
