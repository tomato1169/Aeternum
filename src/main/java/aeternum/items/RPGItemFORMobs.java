package aeternum.items;

import aeternum.Aeternum;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class RPGItemFORMobs
{
    public ItemStack getRPGItem(int id) {
        RPGItemContainer RPGI = RPGItemContainer.getTemplate(id);
        if (RPGI == null) {
            throw new IllegalArgumentException("Предмет с ID " + id + " не найден");
        }
        ItemStack item = new ItemStack(RPGI.getMaterial(), 1);

        if (RPGI.getTexture() != null) {
            setPDC(item, RPGI.getTexture());
        }
        return item;
    }

    private void setPDC(ItemStack item, String value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        NamespacedKey nskey = new NamespacedKey(Aeternum.getInstance(), "texture");
        meta.getPersistentDataContainer().set(
                nskey,
                PersistentDataType.STRING,
                value
        );
        item.setItemMeta(meta);
    }
}
