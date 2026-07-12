package aeternum.items;

import aeternum.Aeternum;
import aeternum.npc.RPGShopContainer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class recipesContainer {
    private final int id;
    private Inventory  inv;
    private static final Map<Integer, recipesContainer> templates = new ConcurrentHashMap<>();


    private recipesContainer(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        String items11 = rs.getString("items1");
        inv = Bukkit.createInventory(null, 54, "§6Рецепт: §c" + id);
        int slotReciped = 10;
        if(items11 != null){
            for(String value : items11.split(";")){
                String[] ip = value.trim().split(" ");
                inv.setItem(slotReciped, getItemStat.GUIItem(new RPGItem().getRPGItem(Integer.parseInt(ip[0]),0,Integer.parseInt(ip[1]),0,0,0,0,0,null)));
                slotReciped += 2;
            }
        }
        slotReciped = 37;
        String items22 = rs.getString("items2");
        if(items22 != null){
            for(String value : items22.split(";")){
                String[] ip = value.trim().split(" ");
                inv.setItem(slotReciped, getItemStat.GUIItem(new RPGItem().getRPGItem(Integer.parseInt(ip[0]),0,Integer.parseInt(ip[1]),0,0,0,0,0,null)));
                slotReciped += 2;
            }
        }
        String[] craft = rs.getString("craft").split(" ");
        inv.setItem(16, getItemStat.GUIItem(new RPGItem().getRPGItem(Integer.parseInt(craft[0]),0,Integer.parseInt(craft[1]),0,0,0,0,0,null)));
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);
        for(int i = 0; i < 54; i++){
            if(inv.getItem(i) == null)
                inv.setItem(i, filler);
        }
    }

    public static void loadFromDB(ResultSet rs) throws SQLException {
        recipesContainer template = new recipesContainer(rs);
        templates.put(template.getId(), template);
    }
    public static recipesContainer getTemplate(int id) {
        return templates.get(id);
    }
}
