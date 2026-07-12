package aeternum.Events;

import aeternum.Aeternum;
import aeternum.Cycles;
import aeternum.players.ActionBar;
import aeternum.players.PlayerManager;
import aeternum.players.RPGDamageble;
import aeternum.players.playerInfo;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class JoinPlayer implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();
        PlayerManager.getInstance().loadPlayer(player);
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        event.getPlayer().getPersistentDataContainer().set(new NamespacedKey(Aeternum.getInstance(), "health"), PersistentDataType.INTEGER, playerInfo.getMaxHealth());
        event.getPlayer().getPersistentDataContainer().set(new NamespacedKey(Aeternum.getInstance(), "focus"), PersistentDataType.INTEGER, playerInfo.getMaxFocus());
        playerInfo.resetArmor();
        Cycles.actionbar(player);
        Cycles.regeneration(player);
        player.setCollidable(false);


        (new BukkitRunnable() {
            public void run() {
                try {
                    if (!player.isOnline()) {
                        cancel();
                    }
                    if (player.getOpenInventory().getType() == InventoryType.CRAFTING){
                        if(player.getOpenInventory().getTopInventory().getItem(1) != null){
                            return;
                        }
                        CraftGui.setCraftingSlot(player, 1, itemPlayerInfo());
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                    cancel();
                }
            }
        }).runTaskTimer(Aeternum.getInstance(), 0L, 30L);
    }


    private ItemStack itemPlayerInfo(){
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName("§6Информация о персонаже");
        item.setItemMeta(meta);
        return item;
    }

}
