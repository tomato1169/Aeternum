package aeternum.players;

import aeternum.Aeternum;
import aeternum.items.getItemStat;
import aeternum.spells.SpellManager;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Random;

public class SpellEventHandler implements Listener {


    @EventHandler
    public void onSwapHandItems(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);

        Player player = event.getPlayer();
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());


        if (playerInfo.getDebuff().get("silence") != null && playerInfo.getDebuff().get("silence") > System.currentTimeMillis()) {
            return;
        }
        ItemStack mainHand = player.getInventory().getItemInMainHand();

        if (!isValidSpellItem(mainHand)) {
            return;
        }

        tryUseQuickSpell(player, playerInfo);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());

        if (shouldSkipEvent(event)) {
            return;
        }

        ItemStack mainHand = player.getInventory().getItemInMainHand();

        if (!isValidSpellItem(mainHand)) {
            return;
        }

        handleSpellCombo(playerInfo, event.getAction());
    }

    private void tryUseQuickSpell(Player player, playerInfo playerInfo) {

        ActionBar.actionbar(player, 1, "§aF");

        if (playerInfo.getSpellcooldown().get(ElementSpellsSelection.Spells.JUMP) != null && playerInfo.getSpellcooldown().get(ElementSpellsSelection.Spells.JUMP) > System.currentTimeMillis()){
            player.sendMessage(Component.text(SpellManager.messageCooldown.get(new Random().nextInt(0, SpellManager.messageCooldown.size()))));
            return;
        }
        playerInfo.getSpellcooldown().put(ElementSpellsSelection.Spells.JUMP, System.currentTimeMillis() + 1500L);
        Vector velocity = player.getLocation().getDirection().normalize().multiply(1.5D).setY(0.5D);
        player.setVelocity(velocity);

        ElementSpellsSelection.Spells spell = playerInfo.getAbilityButtons().get("F");
        if (spell != null) {
            Location target = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(50));
            SpellManager.castSpell(player, spell, target);
        }
    }


    private boolean shouldSkipEvent(PlayerInteractEvent event) {

        ItemStack item = event.getItem();
        if (item != null && item.equals(event.getPlayer().getInventory().getItemInOffHand())) {
            return true;
        }


        if (event.getAction() == Action.PHYSICAL) {
            return true;
        }


        if (item == null) {
            return true;
        }


        return event.getAction() == Action.RIGHT_CLICK_BLOCK &&
                event.getClickedBlock() != null &&
                event.getClickedBlock().getType() == Material.ENDER_CHEST;
    }

    private boolean isValidSpellItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return false;
        }

        int itemType = getItemStat.getItemStat(item, "type", PersistentDataType.INTEGER);
        if (itemType != 2) {
            return false;
        }

        return item.getType() != Material.BOW;
    }

    private void handleSpellCombo(playerInfo playerInfo, Action action) {
        String[] streak = playerInfo.getStreak();

        String actionType = getActionType(action);
        if (actionType.isEmpty()) {
            return;
        }

        if (streak[0] != null) {

            addToCombo(playerInfo, actionType);
        }
        else if (actionType.equals("R")) {

            addToCombo(playerInfo, actionType);
        }
    }

    private String getActionType(Action action) {
        if (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) {
            return "R";
        } else if (action == Action.LEFT_CLICK_BLOCK || action == Action.LEFT_CLICK_AIR) {
            return "L";
        }
        return "";
    }


    private void addToCombo(playerInfo playerInfo, String actionType) {
        String[] streak = playerInfo.getStreak();

        for (int i = 0; i < streak.length; i++) {
            if (streak[i] == null) {
                playerInfo.setStreak(i, actionType);

                if (i == 0) {
                    playerInfo.setSpellstring("§6" + actionType);
                    scheduleComboActivation(playerInfo);
                } else {
                    playerInfo.setSpellstring(playerInfo.getSpellstring() + " - " + actionType);
                }

                ActionBar.actionbar(playerInfo.getPlayer(), 1, playerInfo.getSpellstring());
                break;
            }
        }
    }

    private boolean shouldActivateTwoClickCombo(playerInfo playerInfo) {

        Player player = playerInfo.getPlayer();
        return player.isSneaking();
    }


    private void scheduleComboActivation(playerInfo playerInfo) {
        Player player = playerInfo.getPlayer();

            new BukkitRunnable() {
                @Override
                public void run() {
                    try {
                        String comboKey = playerInfo.getSpellstring()
                                .replaceAll(",", "")
                                .replaceAll(" - ", "")
                                .replaceAll("§6", "")
                                .trim();

                        ElementSpellsSelection.Spells spell = playerInfo.getAbilityButtons().get(comboKey);

                        if (spell != null) {
                            Location target = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(50));
                            SpellManager.castSpell(player, spell, target);


                            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.2f);
                            player.sendTitle("", "§aКомбо: §e" + getComboDisplayName(comboKey), 5, 10, 5);
                        } else {

                            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.3f, 0.5f);
                        }
                    } finally {
                        resetCombo(playerInfo);
                        this.cancel();
                    }
                }
            }.runTaskLater(Aeternum.getInstance(), 15L);

    }

    private String getComboDisplayName(String comboKey) {
        return comboKey.replace("R", "§6R ").replace("L", "§bL ").trim();
    }

    private void resetCombo(playerInfo playerInfo) {
        playerInfo.setStreak(0, null);
        playerInfo.setStreak(1, null);
        playerInfo.setStreak(2, null);
        playerInfo.setSpellstring("");
    }

}