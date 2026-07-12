package aeternum.spells;

import aeternum.Aeternum;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;

public class cursed {


    public static void cursa(Player p, ActiveMob activeMob, Long duration){
        activeMob.getDebuffPlayer().put("playerCurse", p.getName());
        for(Entity ent : activeMob.getEntity().getNearbyEntities(10,10,10)){
            if(!(ent instanceof Player)){
                MobManager.customTarget(ent, activeMob.getEntity());
                MobManager.getActiveMobs().get(ent.getUniqueId()).getDebuffs().put("curse", System.currentTimeMillis() + duration);
                Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                    MobManager.customTarget(ent, null);
                }, duration);
            }
        }
    }
}
