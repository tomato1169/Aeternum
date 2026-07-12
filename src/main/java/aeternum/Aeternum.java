package aeternum;

import aeternum.Commands.*;
import aeternum.DataBase.DataBaseConnection;
import aeternum.DataBase.DatabaseGetter;
import aeternum.Events.*;

import aeternum.auction.auctionItem;
import aeternum.enums.Difficulty;
import aeternum.enums.DungeonDrop;
import aeternum.enums.RaidType;
import aeternum.inventories.InventoryBuilder;
import aeternum.items.RPGItem;
import aeternum.mobs.DamageSystemMob;
import aeternum.mobs.MobManager;
import aeternum.players.*;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.google.gson.Gson;
import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.api.loaders.SlimeLoader;
import com.infernalsuite.asp.api.world.SlimeWorld;

import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import com.infernalsuite.asp.loaders.file.FileLoader;
import com.mojang.serialization.Lifecycle;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;


@Getter
public final class Aeternum extends JavaPlugin {

    @Getter
    private static Aeternum instance;

    private HashMap<String, Inventory> inventorys = new HashMap<>();

    private int patch;

    Gson gson = new Gson();



    public static DataBaseConnection dataBaseConnection;

    public static DatabaseGetter data;

    private HashMap<Integer, Map<Integer, Integer>> shops = new HashMap<>();

    AdvancedSlimePaperAPI asp;
    @Getter
    private static ProtocolManager protocolManager;
    private SlimeLoader loader;

    private HashMap<String, ItemStack> deleteItems = new HashMap<>();

    private final List<SlimeWorldInstance> raidWorlds = new ArrayList<>();



    private HashMap<String, Inventory> invetorys = new HashMap<>();
    @Getter
    private SlimeWorld world;

    @Override
    public void onEnable() {

        instance = this;
        patch = 1;
        protocolManager = ProtocolLibrary.getProtocolManager();
        asp = AdvancedSlimePaperAPI.instance();
        loader = new FileLoader(new File("slime_worlds"));
        try {
            dataBaseConnection = new DataBaseConnection();
            data = new DatabaseGetter();
            getLogger().info("Успешное подключение к базе данных!");
            data.loadMobs();
            data.loadItems();
            data.loadQuests();
            data.loadShop();
            data.loadRecipes();
        } catch (Exception e) {
            getLogger().severe("Ошибка подключения к базе данных: " + e.getMessage());
            e.printStackTrace();
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        onRestart();
        new lags();
        new setLevel();
        new grant();
        new dungeonCommands();
        new enchantInv();
        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            Cycles.actionbar(player);
        }

        Bukkit.getPluginManager().registerEvents(new JoinPlayer(), this);
        Bukkit.getPluginManager().registerEvents(new WorldUtils(), this);
        Bukkit.getPluginManager().registerEvents(new rightClickEvents(), this);
        Bukkit.getPluginManager().registerEvents(new EventsCore(), this);
        Bukkit.getPluginManager().registerEvents(new DamageSystemPVEPlayer(), this);
        Bukkit.getPluginManager().registerEvents(new DamageSystemPVP(), this);
        Bukkit.getPluginManager().registerEvents(new DamageByAny(), this);
        Bukkit.getPluginManager().registerEvents(new DamageSystemMob(), this);
        Bukkit.getPluginManager().registerEvents(new QuitEvent(), this);
        Bukkit.getPluginManager().registerEvents(new SpellEventHandler(), this);
        Bukkit.getPluginManager().registerEvents(new InventoryClickSpells(), this);
        Bukkit.getPluginManager().registerEvents(new rightClickNPCSEvent(), this);
        Bukkit.getPluginManager().registerEvents(new inventoryClosePlayer(), this);

        Bukkit.getScheduler().runTaskLater(this, this::onSetDropsInventory, 20L);

        Bukkit.getScheduler().runTaskLater(this, this::createWorlds, 20L);



        Bukkit.getScheduler().runTaskLater(this, () -> MobManager.spawnNPC(new Location(Bukkit.getWorld("world"),9,57,22),2, true, null), 20L);
        for(auctionItem item : auctionItem.getItems().values()){
            if(auctionItem.onDATE(item)){
                if(item.getSeller().isOnline()){
                    
                }else{
                    deleteItems.put(item.getSeller().getName(), item.getItem());
                }
                auctionItem.getItems().remove(item.getAuctionId());
            }
        }
    }

    private void createWorlds(){
        List<String> worldsName = Arrays.asList("training", "ranch", "forest", "caveraid", "bigcave");
        for(String str : worldsName){
            SlimePropertyMap properties = new SlimePropertyMap();
            try {
                SlimeWorld world = Aeternum.getInstance().getAsp().readWorld(Aeternum.getInstance().getLoader(), str, false, properties);
                SlimeWorldInstance worldInstance = Aeternum.getInstance().getAsp().loadWorld(world, true);
                world.isReadOnly();
                World bukkitWorld = worldInstance.getBukkitWorld();
                bukkitWorld.setDifficulty(org.bukkit.Difficulty.NORMAL);
                bukkitWorld.setSpawnLocation(12, 48, 19);
                bukkitWorld.setSpawnFlags(false, false);
                bukkitWorld.setPVP(false);
                Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                            for (Entity entity : bukkitWorld.getLivingEntities()) {
                                if (entity.getEntitySpawnReason() != CreatureSpawnEvent.SpawnReason.CUSTOM) {
                                    entity.remove();
                                }
                            }
                        }, 20L);
                raidWorlds.add(worldInstance);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void onSetDropsInventory() {
        for (RaidType type : RaidType.values()) {
            if(type.getDifficulty() == Difficulty.START){
                continue;
            }
            Bukkit.broadcastMessage("Processing for RaidType: " + type.getDisplayName() + " Difficulty: " + type.getDifficulty().getDisplayName());
            List<DungeonDrop> drops = DungeonDrop.getDrops(type);
            for (DungeonDrop drop : drops) {
                Bukkit.broadcastMessage("  Drop: " + " (ID: " + drop.getId() + "), Chance for " + type.getDifficulty().getDisplayName() + ": " + drop.getChance(type.getDifficulty()));
            }

            int pageSize = 45;
            int pages = (int) Math.ceil((double) drops.size() / pageSize);

            for (int p = 0; p < pages; p++) {
                InventoryBuilder builder = new InventoryBuilder().size(54).title("§6Награды: " + type.getDisplayName() + " " + type.getDifficulty().getDisplayName() + (p > 0 ? " #" + (p + 1) : ""));

                for (int i = 0; i < pageSize; i++) {
                    int dropIndex = p * pageSize + i;
                    if (dropIndex >= drops.size()) break;

                    DungeonDrop drop = drops.get(dropIndex);

                    if(drop.getChance(type.getDifficulty()) > 0){

                        ItemStack item = new RPGItem().getRPGItem(drop.getId(), 0, 1, 0, 0, 0, 0, 0, null);

                        ItemMeta meta = item.getItemMeta();
                        List<String> lore = meta.getLore();
                        lore.add("");

                        lore.add("§7Шанс выпадения: " + Math.round(drop.getChance(type.getDifficulty()) * 100) + "%");
                        meta.setLore(lore);
                        item.setItemMeta(meta);

                        builder.customItem(i, null, null, null, item);
                    }
                }
                builder.customItem(45, Material.BOOK, "Назад", List.of(), null);
                if(pages > 1){
                    builder.customItem(53, Material.BOOK, "Вперед", List.of(), null);
                }

                String key = type.name() + (p > 0 ? " #" + (p + 1) : "");
                inventorys.put(key, builder.buildForPlayer(null));
                Bukkit.broadcastMessage("Инвентарь: " + key);
            }
        }
    }

    public void onRestart(){
        Bukkit.getScheduler().runTaskLater(this, () -> {
            Bukkit.getServer().shutdown();
        }, 144000L);
    }

    @Override
    public void onDisable() {
        WorldUtils.clearEntity();
        // Plugin shutdown logic
        if (dataBaseConnection != null) {
            dataBaseConnection.close();
        }
        if (!RaidManager.getAllRaids().isEmpty()){
            for(Raids raid : RaidManager.getAllRaids().values()){
                if (raid.getWorldInstance().getBukkitWorld() != null) {
                    raid.getPlayers().forEach(x -> x.teleport(Bukkit.getWorld("world").getSpawnLocation()));
                    Bukkit.unloadWorld(raid.getWorldInstance().getBukkitWorld(), false);
                }
            }
        }
    }

}
