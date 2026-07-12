package aeternum.npc;

import aeternum.Aeternum;
import aeternum.items.RPGItem;
import aeternum.items.getItemStat;
import aeternum.mobs.RPGMobContainer;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class RPGShopContainer {
    private String id;

    private int patch;

    private static final Map<String, RPGShopContainer> templates = new HashMap<>();

    private static final Map<Integer, List<Inventory>> shopPatchesPages = new HashMap<>();

    private static final Map<Integer, Inventory> purchaseInventories = new HashMap<>();


    private RPGShopContainer(ResultSet rs) throws SQLException {
        this.id = rs.getString("idItem");
        String items1 = rs.getString("items1");
        String items2 = rs.getString("items2");
        this.patch = rs.getInt("patch");
        switch (patch){
            case 1 -> {
                String[] str = id.split(" ");
                ItemStack itemToAdd = getItemStat.GUIItem(new RPGItem().getRPGItem(Integer.parseInt(str[0]), 0, Integer.parseInt(str[1]), 0, 0, 0, 0, 0,null));
                List<Inventory> patchPages = shopPatchesPages.computeIfAbsent(1, k -> new ArrayList<>());
                Inventory targetPage = null;
                if (!patchPages.isEmpty()) {
                    Inventory lastPage = patchPages.getLast();
                    HashMap<Integer, ItemStack> leftovers = lastPage.addItem(itemToAdd);
                    if (leftovers.isEmpty()) {
                        targetPage = lastPage;
                    } else {
                        int nextPageNum = patchPages.size() + 1;
                        targetPage = Bukkit.createInventory(null, 54, "§6Магазин - Страница " + nextPageNum);
                        patchPages.add(targetPage);
                        targetPage.addItem(itemToAdd);
                    }
                } else {
                    targetPage = Bukkit.createInventory(null, 54, "§6Магазин - Страница 1");
                    patchPages.add(targetPage);
                    targetPage.addItem(itemToAdd);
                }
            }
            case 2 -> {

            }
        }
        int slotItem = 10;
       /* if(items1 != null){
            for(String item : items1.split(";")){
                String[] str = item.split(" ");
                inv.setItem(slotItem, getItemStat.GUIItem(new RPGItem().getRPGItem(Integer.parseInt(str[0]),0,Integer.parseInt(str[1]),0,0,0,0,0,null)));
                slotItem += 2;
            }
        }
        slotItem = 37;
        if(items2 != null){
            for(String item : items2.split(";")){
                String[] str = item.split(" ");
                inv.setItem(slotItem, getItemStat.GUIItem(new RPGItem().getRPGItem(Integer.parseInt(str[0]),0,Integer.parseInt(str[1]),0,0,0,0,0,null)));
                slotItem += 2;
            }
        }

        */
    }

    public static void loadFromDB(ResultSet rs) throws SQLException {
        RPGShopContainer template = new RPGShopContainer(rs);
        templates.put(template.getId(), template);
    }

    public boolean isAvailableForPatch() {
        return patch <= Aeternum.getInstance().getPatch();
    }

    public static RPGShopContainer getTemplate(int id) {
        return templates.get(id);
    }

}
