package aeternum;

import aeternum.players.ActionBar;
import aeternum.players.PlayerManager;
import aeternum.players.RPGDamageble;
import aeternum.players.playerInfo;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class Cycles {
    public static void actionbar(final Player player) {
        (new BukkitRunnable() {
            public void run() {
                try {
                    if (!player.isOnline()) {
                        cancel();
                        return;
                    }
                    ActionBar.actionbar(player, 0, null);
                } catch (IndexOutOfBoundsException exception) {
                    cancel();
                }
            }
        }).runTaskTimer(Aeternum.getInstance(), 5L, 30L);
    }

    public static void regeneration(final Player player) {
        (new BukkitRunnable() {
            public void run() {
                try {
                    if (!player.isOnline()) {
                        cancel();
                        return;
                    }
                    playerInfo p = PlayerManager.getInstance().getPlayer(player.getName());
                    int regen = p.getRegen();
                    int manaregeneration = p.getFocusregen();
                    if(p.getDebuff().get("ct") != null && p.getDebuff().get("ct") > System.currentTimeMillis()){
                        return;
                    }
                    RPGDamageble.setMana((Entity)player, Math.min(Math.round((p.getFocus() + manaregeneration)), p.getMaxFocus()));
                    RPGDamageble.setHealth((Entity)player, Math.min(Math.round((p.getHealth() + regen)), p.getMaxHealth()), null);
                    ActionBar.actionbar(player, 0, null);
                } catch (Exception exception) {
                    exception.printStackTrace();
                    cancel();
                    return;
                }
            }
        }).runTaskTimer((Plugin)Aeternum.getInstance(), 0L, 30L);
    }
}
