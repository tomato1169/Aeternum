package aeternum.Events;

import aeternum.players.PlayerManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class QuitEvent implements Listener {

    @EventHandler
    public void onQuit(PlayerQuitEvent event){
        PlayerManager.getInstance().unloadPlayer(event.getPlayer());
    }
}
