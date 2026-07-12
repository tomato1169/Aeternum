package aeternum.Events.clickInRaids;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerInteractEvent;

public class clickInForestRaid
{

    public static void onClick(PlayerInteractEvent e){
        e.getClickedBlock().setType(Material.COBBLESTONE);
    }
}
