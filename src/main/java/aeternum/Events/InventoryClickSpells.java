package aeternum.Events;

import aeternum.WorldUtils;
import aeternum.enums.RaidType;
import aeternum.inventories.PlayerInventories;
import aeternum.inventories.questsInventory;
import aeternum.items.getItemStat;
import aeternum.players.ElementSelection;
import aeternum.players.ElementSpellsSelection;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;

import aeternum.spells.runesStats.RuneType;
import net.minecraft.world.entity.Interaction;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import static aeternum.players.ElementSpellsSelection.SPELLS_ELEMENT;

public class InventoryClickSpells implements Listener {

    private static final HashMap<String, ElementSpellsSelection.Spells> spellsHashMap = new HashMap<>();

    static {
        spellsHashMap.put("§4Огненный шар", ElementSpellsSelection.Spells.FIREBALL);
        spellsHashMap.put("§4Огненная стена", ElementSpellsSelection.Spells.FIREAREA);
        spellsHashMap.put("§bЛедяной шар", ElementSpellsSelection.Spells.ICEBALL);
        spellsHashMap.put("§bЛедяная область", ElementSpellsSelection.Spells.ICEAREA);
        spellsHashMap.put("§2Земляной шар", ElementSpellsSelection.Spells.EARTHBALL);
        spellsHashMap.put("§2Земляной шип", ElementSpellsSelection.Spells.EARTHSPIKE);
        spellsHashMap.put("§fШар воздуха", ElementSpellsSelection.Spells.AIRBALL);
        spellsHashMap.put("§fОбласть ветра", ElementSpellsSelection.Spells.AIRAREA);
        spellsHashMap.put("§8Шар тьмы", ElementSpellsSelection.Spells.DARKBALL);
        spellsHashMap.put("§8Темная зона", ElementSpellsSelection.Spells.DARKAREA);
        spellsHashMap.put("§6Шар света", ElementSpellsSelection.Spells.LIGHTBALL);
        spellsHashMap.put("§6Лучезарность", ElementSpellsSelection.Spells.LIGHTAREA);
        spellsHashMap.put("§eМолния", ElementSpellsSelection.Spells.LIGHTNING);
        spellsHashMap.put("§eГромовой круг", ElementSpellsSelection.Spells.LIGHTNINGAREA);
    }

    public void clickInInfoPlayerInventory(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        if (e.getClickedInventory().getSize() == 5) {
            if (e.getSlot() == 1 && e.getCurrentItem() != null) {
                p.openInventory(PlayerInventories.playerInfoInventory(p));
                e.setCancelled(true);
                return;
            }
        }
        if (e.getView().getTitle().equals("§6Информация о персонаже")) {
            e.setCancelled(true);
            if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Настройки")) {
                p.openInventory(PlayerInventories.playerSettings(p));
            }
            if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Способности")) {
                p.openInventory(ElementSpellsSelection.createSelection(p));
            }
            if(e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Коллекции")){
                p.openInventory(PlayerInventories.collectionsInventory(p));
            }
            if(e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Задания")){
                p.openInventory(questsInventory.allQuestsInventory(p));
            }
            if(e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Характеристики")){
                p.openInventory(PlayerInventories.statsPlayer(p));
            }
        }
    }

    public void clickInCollection(InventoryClickEvent e){
        Player p = (Player) e.getWhoClicked();
        if(e.getView().getTitle().equals("§6Коллекции")){
            e.setCancelled(true);
            switch (e.getSlot()){
                case 1 -> p.openInventory(PlayerInventories.collectionInventory(p, RaidType.RANCH_EASY));
                case 3 -> p.openInventory(PlayerInventories.collectionInventory(p, RaidType.FOREST_EASY));
                case 5 -> p.openInventory(PlayerInventories.collectionInventory(p, RaidType.CAVE_EASY));
            }
        }
    }

    @EventHandler
    public void handleClick(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        clickInInfoPlayerInventory(e);
        clickInCollection(e);
        if (e.getView().getTitle().equals("§6Выбор стихии:")) {
            e.setCancelled(true);
            switch (e.getView().getTopInventory().getItem(e.getSlot()).getType()) {
                case FEATHER -> {
                    player.getElements().add(ElementSelection.Element.AIR);
                    Bukkit.broadcastMessage("Это воздух");
                    p.closeInventory();
                }
                case GRASS_BLOCK -> {
                    player.getElements().add(ElementSelection.Element.EARTH);
                    Bukkit.broadcastMessage("Это земля");
                    p.closeInventory();
                }
                case SNOWBALL -> {
                    player.getElements().add(ElementSelection.Element.ICE);
                    Bukkit.broadcastMessage("Это лед");
                    p.closeInventory();
                }
                case BLAZE_POWDER -> {
                    player.getElements().add(ElementSelection.Element.FIRE);
                    Bukkit.broadcastMessage("Это огонь");
                    p.closeInventory();
                }
            }

            return;
        }

        if (e.getView().getTitle().equals("§6Способности: ")) {
            e.setCancelled(true);
            if (e.getClickedInventory() == e.getView().getTopInventory()) {
                if(e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Выбор стихий")){
                    p.openInventory(ElementSelection.createSelection(p));
                }
                if (!e.getCurrentItem().getItemMeta().getDisplayName().equals(" ")) {

                    if (spellsHashMap.get(e.getCurrentItem().getItemMeta().getDisplayName()) != null) {
                        PlayerManager.getInstance().getPlayer(p.getName()).setSpellsForInventoryOpen(spellsHashMap.get(e.getCurrentItem().getItemMeta().getDisplayName()));
                        p.openInventory(ElementSpellsSelection.streakSpell(p, spellsHashMap.get(e.getCurrentItem().getItemMeta().getDisplayName())));
                    }

                }
            }
            return;
        }
        if (e.getView().getTitle().startsWith("Способность: ")) {
            e.setCancelled(true);
            if(e.getCurrentItem() == null){
                return;
            }
            if (e.getClickedInventory() == e.getView().getBottomInventory()) {
                int type = getItemStat.getItemStat(e.getCurrentItem(), "type", PersistentDataType.INTEGER);
                if (type == 5) {
                    int id = getItemStat.getItemStat(e.getCurrentItem(), "id", PersistentDataType.INTEGER);
                    Optional<RuneType> foundRune = Arrays.stream(RuneType.values())
                            .filter(rune -> rune.getId() == id)
                            .findFirst();

                    if (foundRune.isPresent()) {
                        RuneType rune = foundRune.get();

                        if (rune.isCompatibleWith(player.getSpellsForInventoryOpen())) {
                            ItemStack itemStack = e.getCurrentItem();
                            e.getCurrentItem().setType(Material.AIR);
                            e.getView().getTopInventory().setItem(22, itemStack);
                            player.getActiveRunes().put(player.getSpellsForInventoryOpen(), rune.getDisplayName());
                            p.sendMessage(WorldUtils.worldName() + " Руна подходит: " + rune);
                        } else {
                            p.sendMessage(WorldUtils.worldName() + " §4Эта руна не подходит к твоему спеллу!");
                        }
                    } else {
                        return;
                    }
                }else {
                    p.sendMessage(WorldUtils.worldName() + " §4Это не руна!!!");
                    return;
                }
            }
            if (e.getClickedInventory() == e.getView().getTopInventory()) {
                e.setCancelled(true);
                if (e.getCurrentItem().getItemMeta().getDisplayName().equals("§6Назад"))
                    p.openInventory(Objects.requireNonNull(ElementSpellsSelection.createSelection(p)));
                if (e.getSlot() >= 37 && e.getSlot() <= 43) {
                    String streak = e.getCurrentItem().getItemMeta().getDisplayName().replace("Right", "R").replace("§6", "").replace("-", "").replace("Left", "L");
                    player.getAbilityButtons().entrySet().stream()
                            .filter(entry -> entry.getValue() == player.getSpellsForInventoryOpen())
                            .findFirst()
                            .ifPresent(entry -> player.getAbilityButtons().put(entry.getKey(), null));

                    player.getAbilityButtons().put(streak, player.getSpellsForInventoryOpen());
                    p.openInventory(ElementSpellsSelection.streakSpell(p, spellsHashMap.get(e.getClickedInventory().getItem(4).getItemMeta().getDisplayName())));
                }
            }
        }
    }

}
