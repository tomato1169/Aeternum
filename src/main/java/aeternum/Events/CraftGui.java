package aeternum.Events;

import aeternum.Aeternum;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

public class CraftGui {

    public static void setCraftingSlot(Player player, int slot, ItemStack item) {
        try {
            if (slot < 1 || slot > 4) return;

            int windowId = player.getOpenInventory().getTopInventory().getType() == InventoryType.CRAFTING ?
                    0 : -1;

            if (windowId == -1) return;

            PacketContainer packet = ProtocolLibrary.getProtocolManager()
                    .createPacket(PacketType.Play.Server.SET_SLOT);

            packet.getIntegers()
                    .write(0, windowId)
                    .write(1, 0)
                    .write(2, slot);

            packet.getItemModifier().write(0, item);

            ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
