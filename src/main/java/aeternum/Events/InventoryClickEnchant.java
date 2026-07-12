package aeternum.Events;

import aeternum.items.RPGItem;
import aeternum.items.getItemStat;
import aeternum.players.PlayerManager;
import aeternum.players.chance;
import aeternum.players.playerInfo;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.world.inventory.Slot;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class InventoryClickEnchant {
    static List<Integer> idEnchant = new ArrayList<>();

    static {
        idEnchant.add(6);
        idEnchant.add(7);
        idEnchant.add(8);
        idEnchant.add(9);

    }

    public static void onClickEnchant(InventoryClickEvent e) {
        playerInfo player = PlayerManager.getInstance().getPlayer(e.getWhoClicked().getName());

            if (e.getCurrentItem() == null) {
                return;
            }

            if (e.getClickedInventory() == e.getView().getBottomInventory()) {
                int id = getItemStat.getItemStat(e.getCurrentItem(), "id", PersistentDataType.INTEGER);
                int type = getItemStat.getItemStat(e.getCurrentItem(), "type", PersistentDataType.INTEGER);
                ItemStack item = e.getCurrentItem();
                if (type == 2 || type == 3) {
                    if (e.getView().getTopInventory().getItem(9) != null) {
                        player.getPlayer().getInventory().addItem(e.getView().getTopInventory().getItem(9));
                    }
                    e.getView().getTopInventory().setItem(9, item);
                    e.getView().getBottomInventory().getItem(e.getSlot()).setAmount(0);

                }
                if (idEnchant.contains(id)) {

                    for (int slotIndex : new int[]{11, 15, 22, 4}) {
                        ItemStack targetSlotItem = e.getView().getTopInventory().getItem(slotIndex);

                        if (targetSlotItem == null) {

                            ItemStack itemToPlace = item.clone();
                            itemToPlace.setAmount(1);

                            e.getView().getTopInventory().setItem(slotIndex, itemToPlace);

                            switch (id) {
                                case 6 -> player.getStones()[player.getStoneSlot()] = 0;
                                case 7 -> player.getStones()[player.getStoneSlot()] = 1;
                                case 8 -> player.getStones()[player.getStoneSlot()] = 2;
                                case 9 -> player.getStones()[player.getStoneSlot()] = 3;
                            }
                            player.setStoneSlot(+1);

                            if (e.getCurrentItem().getAmount() > 1) {
                                e.getCurrentItem().setAmount(e.getCurrentItem().getAmount() - 1);
                            } else {
                                e.setCurrentItem(null);
                            }

                            return;
                        }
                    }
                }

            } else if (e.getClickedInventory() == e.getView().getTopInventory()) {
                if (e.getSlot() == 17) {
                    if (e.getView().getTopInventory().getItem(9) == null) {
                        player.getPlayer().sendMessage("У вас нет предмета!");
                        return;
                    }
                    int result = new Random().nextInt(1, 100);
                    if (result <= chance.calculateSuccessChance(getItemStat.getItemStat(e.getView().getTopInventory().getItem(9), "enchant", PersistentDataType.INTEGER), player.getStones())) {
                        int id = getItemStat.getItemStat(e.getView().getTopInventory().getItem(9), "id", PersistentDataType.INTEGER);
                        player.getPlayer().getInventory().addItem(new RPGItem().getRPGItem(id, getItemStat.getItemStat(e.getView().getTopInventory().getItem(9), "enchant", PersistentDataType.INTEGER) + 1, 1, 0, 0, 0, 0, 0, player));
                        e.getView().getTopInventory().clear();
                        player.setStoneSlot(0);
                        Arrays.fill(player.getStones(), 0);
                        player.getPlayer().closeInventory();
                        player.getPlayer().sendMessage("Успех");
                    } else {
                        e.getView().getTopInventory().clear();
                        player.setStoneSlot(0);
                        Arrays.fill(player.getStones(), 0);
                        player.getPlayer().closeInventory();
                        player.getPlayer().sendMessage("Провал");
                    }
                }
            }
        }

    }


