package aeternum.players;

import aeternum.Aeternum;
import aeternum.Quests.QuestBuilder;
import aeternum.WorldUtils;
import aeternum.items.RPGItem;
import aeternum.items.getItemStat;
import com.google.gson.Gson;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import com.google.gson.reflect.TypeToken;
import org.bukkit.scheduler.BukkitRunnable;

import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;


@Setter @Getter
public class playerInfo
{
    private Player player;

    private int level;

    private int skillpoint;

    private long xp;

    private long lxp;

    private int trainingStage;


    private String name;

    private String prefix;

    private double xpModifier;

    private int ecsize;

    private Entity npcForTrainig;

    private SlimeWorldInstance trainingWorld;

    private HashMap<String, Inventory> inventoriesPlayer = new HashMap<>(); // ec,rc,arts

    private HashMap<String, Integer> protectiveStats = new HashMap<>();

    private boolean rcEnabled;

    private String[] streakAbility;

    private HashMap<String, String> spells = new HashMap<>();

    private HashMap<String, String> curses = new HashMap<>();

    private TreeSet<Integer> learnedSpells = new TreeSet<>();


    private HashMap<Integer, Integer> killedMobs = new HashMap<>();

    private HashMap<Integer, Integer> quests = new HashMap<>();

    private Raids raid;

    private boolean trainigRaid = false;

    private int money;

    private HashMap<ElementSpellsSelection.Spells, Long> spellcooldown = new HashMap<>(); //Кулдаун спеллов

    private BitSet settings = new BitSet(); //настройки

    private String[] streak; // сам стрик

    private String spellstring; //Стрик для каста

    private  LinkedHashMap<String, ElementSpellsSelection.Spells> abilityButtons = new  LinkedHashMap<>(); //Стрик - спелл


    private HashMap<String, Integer> talents = new HashMap<>();
    private HashMap<String, Integer> attributes = new HashMap<>();

    private ElementSpellsSelection.Spells spellsForInventoryOpen;

    private HashMap<String, Boolean> activatedtalents = new HashMap<>();
    private HashMap<String, Integer> talentsPoints = new HashMap<>();

    private HashMap<Integer, BitSet> collectionRaids = new HashMap<>();

    private String raidDataJson = "{}";


    private PlayerRaidData raidDataCache;

    private statsPlayer stats;

    private Player playerInvite;

    private boolean savezone;

    private boolean cast;

    private HashMap<String, Long> debuff = new HashMap<>();

    private double attackSpeedBuff = 0;

    private double baseLuck = 1.0;


    private List<ElementSelection.Element> elements = new ArrayList<>();

    private HashMap<String, Location> targetAtAirBall = new HashMap<>();

    private BitSet buffForCollections = new BitSet(3);

    private int slot;

    int[] stones = {-1,-1,-1,-1};
    int stoneSlot = 0;

    private HashMap<String, Player> party = new HashMap<>();
    Gson gson = new Gson();

    private ArrayList<String> Allrunes = new ArrayList<>();

    private HashMap<ElementSpellsSelection.Spells, String> activeRunes = new HashMap<>();

    private int health;
    private int focus;
    private int armor;
    private int shield;
    private int resistance;
    private int regen;
    private int focusregen;


    private Set<Integer> idItemsForQuests = new HashSet<>();





    private int group;

    public playerInfo(Player p) throws SQLException {
        this.player = p;
        this.name = p.getName();
        addRunesPlayer();
        this.streak = new String[3];
        addBind();

        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM players")) {
            ResultSet res = ps.executeQuery(String.format("SELECT * FROM players WHERE name='%s'", p.getName()));
            if (res.next()){
                Type mobs = (new TypeToken<HashMap<Integer, Integer>>() {
                }).getType();
                String mobsDB = res.getString("mobs");
                if(mobsDB != null){
                    this.killedMobs = this.gson.fromJson(mobsDB, mobs);
                }
                loadCollections(res.getString("collections"));
                this.level = res.getInt("level");
                this.skillpoint = res.getInt("skillpoint");
                this.xp = res.getInt("xp");
                this.xpModifier = 0.0D;
                this.ecsize = res.getInt("ecsize");
                this.money = res.getInt("money");
                int rcEnabled1 = res.getInt("rcEnabled");
                this.rcEnabled = (rcEnabled1 == 1);
                this.raidDataCache = PlayerRaidData.fromJson(res.getString("raiddaily"));
                this.trainingStage = res.getInt("training");
                String spells = res.getString("spells");
                String learnedSpell = res.getString("learnedSpells");
                setQuestsStatus(res.getString("quests"));
                Type learnedSpellsToken = (new TypeToken<TreeSet<Integer>>() {
                }).getType();
                if (learnedSpell == null) {
                    this.learnedSpells = null;
                } else {
                    this.learnedSpells = this.gson.fromJson(learnedSpell, learnedSpellsToken);
                }
                this.stats = statsPlayer.fromJson("");

                this.settings = new BitSet();
                (new BukkitRunnable() {
                    public void run() {
                        try {
                            settingsPlayer.setSettings(getPlayer());
                        } catch (IndexOutOfBoundsException exception) {
                            cancel();
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    }
                }).runTaskLater(Aeternum.getInstance(), 10L);
            }else {
                ps.executeUpdate("INSERT INTO players(name) VALUES ('" + p
                        .getName() + "')");
                this.trainingStage = 1;
                this.level = 1;
                this.collectionRaids.put(1, new BitSet());
                this.collectionRaids.put(2, new BitSet());
                this.collectionRaids.put(3, new BitSet());
                setQuestsStatus(null);
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        if(trainingStage != 6){
           createWorldTraining();
        }

    }

    private void setQuestsStatus(String value){
        if(value != null){
            Type quests = (new TypeToken<HashMap<Integer, Integer>>() {
            }).getType();
            this.quests = this.gson.fromJson(value, quests);
        }else{
            int quests = QuestBuilder.quests.size();
            for(int i = 1; i <= quests; i++){
                        if(i == 1){
                            this.quests.put(i, 1);
                        }else{
                            this.quests.put(i, 3);
                        }
                    }

        }
        Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () ->
                questsPlayer.updateStatus(this), 10L);
    }


    private void createWorldTraining(){

            Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), () -> {
                player.teleport(new Location(Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld(), 7,1,1,180,0));
                onStage();
            }, 20L);

    }

    private void onStage(){
        if(this.trainingStage == 1 || this.trainingStage == 2){
            trainingstage.spawnNPC(this, 1);
            if(this.trainingStage == 2){
                trainingstage.stageTwo(this.player);
            }
        }else{
            trainingstage.spawnNPC(this, 2);
        }
    }

    private void addBind(){
        String[] combos = {"R", "RR", "RL", "RRR", "RRL", "RLR", "RLL"};
        for (String combo : combos) {
            this.abilityButtons.put(combo, null);
        }
    }

    public void loadCollections(String savedData) {
        if (savedData == null || savedData.isEmpty()) {
            return;
        }

        String[] raidEntries = savedData.split(";");
        Map<Integer, BitSet> collectionsMap = this.getCollectionRaids();

        for (String entry : raidEntries) {
            String[] parts = entry.split(":", 2);
            if (parts.length != 2) continue;

            try {
                int raidId = Integer.parseInt(parts[0]);
                String bitsString = parts[1];

                BitSet dungeonCollection = new BitSet();

                if (!bitsString.isEmpty()) {
                    String[] bitIndices = bitsString.split(",");
                    for (String bitIndexStr : bitIndices) {
                        if (!bitIndexStr.isEmpty()) {
                            int bitIndex = Integer.parseInt(bitIndexStr);
                            dungeonCollection.set(bitIndex);
                        }
                    }
                }

                collectionsMap.put(raidId, dungeonCollection);

            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
    }


    public static BitSet stringToBitSet(String data) {
        BitSet bitSet = new BitSet();
        if (data == null || data.trim().isEmpty()) {
            return bitSet;
        }
        String[] parts = data.split(",");

        for (String part : parts) {
            try {
                int index = Integer.parseInt(part.trim());
                bitSet.set(index);
            } catch (NumberFormatException e) {
                Bukkit.getLogger().info(e.getMessage());
            }
        }
        return bitSet;
    }



    private void addUpdateForCollections(int idCollections){
        switch (idCollections){
            case 1 -> {
                this.buffForCollections.set(0); //Добавляет 10% хп
                resetArmor();
            }
            case  2 -> {
                this.buffForCollections.set(1); //Добавляет 10% урона от любого источника
            }
        }
    }

    public void addRunesPlayer(){

        activeRunes.put(ElementSpellsSelection.Spells.FIREBALL, "default");
        activeRunes.put(ElementSpellsSelection.Spells.FIREAREA, "default");
        activeRunes.put(ElementSpellsSelection.Spells.FIREBUFF, "default");

        activeRunes.put(ElementSpellsSelection.Spells.ICEBALL, "default");
        activeRunes.put(ElementSpellsSelection.Spells.ICEAREA, "default");
        activeRunes.put(ElementSpellsSelection.Spells.ICEBUFF, "default");

        activeRunes.put(ElementSpellsSelection.Spells.AIRBALL, "default");
        activeRunes.put(ElementSpellsSelection.Spells.AIRAREA, "default");
        activeRunes.put(ElementSpellsSelection.Spells.AIRBUFF, "default");

        activeRunes.put(ElementSpellsSelection.Spells.EARTHBALL, "default");
        activeRunes.put(ElementSpellsSelection.Spells.EARTHSPIKE, "default");
        activeRunes.put(ElementSpellsSelection.Spells.EARTHBUFF, "default");


        activeRunes.put(ElementSpellsSelection.Spells.DARKBALL, "default");
        activeRunes.put(ElementSpellsSelection.Spells.DARKAREA, "default");
        activeRunes.put(ElementSpellsSelection.Spells.DARKBUFF, "default");

        activeRunes.put(ElementSpellsSelection.Spells.LIGHTBALL, "default");
        activeRunes.put(ElementSpellsSelection.Spells.LIGHTAREA, "default");
        activeRunes.put(ElementSpellsSelection.Spells.LIGHTBUFF, "default");

        activeRunes.put(ElementSpellsSelection.Spells.LIGHTNING, "default");
        activeRunes.put(ElementSpellsSelection.Spells.LIGHTNINGAREA, "default");
        activeRunes.put(ElementSpellsSelection.Spells.LIGHTNINGBUFF, "default");
        
    }

    public void resetArmor() {
        if(this == null){
            return;
        }
        int health = 0;
        int mana = 0;
        this.health = 20 + (Levels.getHealthForLevel(this.level) + health);
        if (buffForCollections.get(0)) this.health += (int) (this.health * 0.1);
        this.focus = 100;
        this.regen = 3;
        this.focus = 5;
        this.armor = 0;
        this.resistance = 0;
        Arrays.stream(this.player.getInventory().getArmorContents()).filter(item -> item != null && item.getType() != Material.AIR).
        forEach(itemStack -> {
            this.health += getItemStat.getItemStat(itemStack, "health", PersistentDataType.INTEGER) != null ? getItemStat.getItemStat(itemStack, "health", PersistentDataType.INTEGER) : 0;
            this.armor += getItemStat.getItemStat(itemStack, "armor", PersistentDataType.INTEGER) != null ? getItemStat.getItemStat(itemStack, "armor", PersistentDataType.INTEGER) : 0;
            this.shield += getItemStat.getItemStat(itemStack, "shield", PersistentDataType.INTEGER) != null ? getItemStat.getItemStat(itemStack, "shield", PersistentDataType.INTEGER) : 0;
            this.regen += getItemStat.getItemStat(itemStack, "regen", PersistentDataType.INTEGER) != null ? getItemStat.getItemStat(itemStack, "regen", PersistentDataType.INTEGER) : 0;
            this.stats.setLuck(this.stats.getLuck() + (getItemStat.getItemStat(itemStack, "luck", PersistentDataType.INTEGER) != null ? getItemStat.getItemStat(itemStack, "luck", PersistentDataType.INTEGER) : 0));
        });
        this.baseLuck = stats.getLuckMultiplier();

    }


    public PlayerRaidData getRaidDataCache() {
        if (raidDataCache == null) {
            raidDataCache = PlayerRaidData.fromJson(raidDataJson);
        }
        return raidDataCache;
    }

    public void updateRaidJson() {
        if (raidDataCache != null) {
            raidDataJson = raidDataCache.toJson();
        }
    }


    public int getHealth() {
        return player.getPersistentDataContainer().getOrDefault(
                getItemStat.keys.get("health"),
                PersistentDataType.INTEGER,
                20
        );
    }

    public int getFocus() {
        return player.getPersistentDataContainer().getOrDefault(
                getItemStat.keys.get("focus"),
                PersistentDataType.INTEGER,
                100
        );
    }

    public void setHealth(int health) {
        player.getPersistentDataContainer().set(getItemStat.keys.get("health"), PersistentDataType.INTEGER, health);
    }

    public void setFocus(int focus) {
        player.getPersistentDataContainer().set(getItemStat.keys.get("focus"), PersistentDataType.INTEGER, focus);
    }

    public int getMaxHealth() {
        if (this.health != 0)
            return this.health;
        return 1;
    }

    public int getMaxFocus() {
        if (this.focus != 0)
            return this.focus;
        return 1;
    }


    public void setStreak(int i, String actionType) {
       this.streak[i] = actionType;
    }
}
