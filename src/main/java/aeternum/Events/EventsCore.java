package aeternum.Events;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.players.PlayerManager;
import aeternum.players.RaidManager;
import aeternum.players.Raids;
import aeternum.players.playerInfo;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketListener;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.util.profiling.jfr.event.PacketEvent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class EventsCore implements Listener {




    public void registerHotbarListener() {

    }

    @EventHandler
    public void onTeleportWorld(PlayerChangedWorldEvent e) {
        Player player = e.getPlayer();
        World fromWorld = e.getFrom();


        if (fromWorld.getName().equals("world")) return;

        Raids raid = RaidManager.getRaidByPlayer(player);
        if (raid == null) return;

        LinkedHashSet<Player> raidPlayers = raid.getPlayers();
        Set<Entity> raidEntities = raid.getEntitiesForRaid();

        for (Player other : fromWorld.getPlayers()) {
            if (raidPlayers.contains(other)) continue;

            other.hidePlayer(Aeternum.getInstance(), player);
            player.hidePlayer(Aeternum.getInstance(), other);
        }
        for (Entity entity : fromWorld.getLivingEntities()) {
            if (raidEntities.contains(entity)) continue;
            player.hideEntity(Aeternum.getInstance(), entity);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent e){
        if(PlainTextComponentSerializer.plainText().serialize(e.getView().title()).startsWith("Награды: ") || PlainTextComponentSerializer.plainText().serialize(e.getView().title()).equals("Обучение")
    || PlainTextComponentSerializer.plainText().serialize(e.getView().title()).equals("Задания")){
            e.setCancelled(true);
            return;
        }
        e.setCancelled(true);
        if(PlainTextComponentSerializer.plainText().serialize(e.getView().title()).startsWith("Рецепт: ")){
            clickinRecipe.hahdleClick(e);
            return;
        }
        if(PlainTextComponentSerializer.plainText().serialize(e.getView().title()).startsWith("Продажа ")){
            clickinRecipe.clickSell(e);
            return;
        }
        if (PlainTextComponentSerializer.plainText().serialize(e.getView().title()).equals("Улучшение")) {
            InventoryClickEnchant.onClickEnchant(e);
            return;
        }
        if (PlainTextComponentSerializer.plainText().serialize(e.getView().title()).startsWith("Характеристики:")) {
            PlayerStastClick.onClickInventory(e);
            return;
        }
        InventoryClickInRaids.hahdleClick(e);
    }

    @EventHandler
    public void onRegeneration(EntityRegainHealthEvent e) {
        e.setCancelled(true);
    }




    @EventHandler
    public void onSandFalling(BlockSpreadEvent e) {
        if (e.getBlock().getType() == Material.DAYLIGHT_DETECTOR)
            e.setCancelled(false);
    }
    @EventHandler
    public void tntOff(BlockExplodeEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onEat(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player)
            event.setCancelled(true);
    }

    @EventHandler
    public void teleport(PlayerTeleportEvent e) {
        if (e.getCause() == PlayerTeleportEvent.TeleportCause.SPECTATE)
            e.setCancelled(true);
    }

    @EventHandler
    public void explode(EntityExplodeEvent e) {
        if (e.getEntity() instanceof org.bukkit.entity.Fireball) {
            List<Block> blocks = e.blockList();
            blocks.clear();
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (e.getPlayer().getGameMode() == GameMode.SURVIVAL )
            e.setCancelled(true);
    }


    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (e.getPlayer().getGameMode() == GameMode.SURVIVAL)
            e.setCancelled(true);
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent e) {
        e.getDrops().clear();
        e.setDroppedExp(0);
    }

    @EventHandler
    public void weatherClear(WeatherChangeEvent e) {
        e.setCancelled(e.toWeatherState());
    }

    @EventHandler
    public void noUproot(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL && event.getClickedBlock().getType() == Material.FARMLAND)
            event.setCancelled(true);
    }

    @EventHandler
    public void Bottle(PlayerInteractEvent event) {
        Player p = event.getPlayer();
        if (p.getInventory().getItemInMainHand().getType() == Material.GLASS_BOTTLE)
            event.setCancelled(true);
    }

    @EventHandler
    public void onSpawn(CreatureSpawnEvent e) {
        if (e.getSpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM)
            e.setCancelled(true);
    }

    @EventHandler
    public void onRost(BlockGrowEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onEntity(EntityChangeBlockEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onBurn(BlockBurnEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onPhysics(BlockPhysicsEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onStructure(StructureGrowEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onBlockFrom(BlockFromToEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onEntityBlock(EntityBlockFormEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onSpread(BlockSpreadEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onFade(BlockFadeEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onEggSpawnEvent(ItemSpawnEvent event) {
        Item ITEM = event.getEntity();
        if (ITEM.getItemStack().getType() == Material.EGG && !ITEM.getItemStack().hasItemMeta())
            for (Entity entity : ITEM.getNearbyEntities(0.5D, 1.0D, 0.5D)) {
                if (entity.getType() == EntityType.CHICKEN) {
                    event.setCancelled(true);
                    return;
                }
            }
    }



    public static void unmount(Player p) {
        if (p.getVehicle() != null)
            p.getVehicle().remove();
    }

    @EventHandler
    public void onVehicleExit(VehicleExitEvent e) {
        e.getVehicle().remove();
    }

    @EventHandler
    public void craft(CraftItemEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onBurn(EntityCombustEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void ignite(BlockIgniteEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void leafdecay(LeavesDecayEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void itemFrameItemRemoval(EntityDamageEvent e) {
        if (e.getEntity() instanceof org.bukkit.entity.ItemFrame)
            e.setCancelled(true);
    }

    @EventHandler
    public void onFrameBrake(HangingBreakByEntityEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void handleDeathEvent(EntityDamageEvent entityDamageEvent) {
        Entity damagedEntity = entityDamageEvent.getEntity();
        if (damagedEntity.getClass().isAssignableFrom(Player.class)) {
            Player player = (Player)damagedEntity;
            if (entityDamageEvent.getFinalDamage() >= player.getHealth()) {
                entityDamageEvent.setCancelled(false);

            }
        }
    }
}