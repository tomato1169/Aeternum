package aeternum.players;

import aeternum.enums.Difficulty;
import aeternum.enums.DungeonDrop;
import aeternum.enums.RaidType;
import aeternum.items.RPGItem;
import com.google.gson.Gson;

import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.item.Rarity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Getter
@Setter
public class Raids {

    static HashMap<String, Raids> raids = new HashMap<>();

    private final Player leader;

    private final RaidType type;

    private int stage;

    private boolean active;

    private SlimeWorldInstance worldInstance;

    private Entity npc;

    private Location locNPCAndLocChest;

    private String event = "";

    private Inventory inv;

    private long timeStart;
    private long timeEnd;

    private int maxDrop;

    private boolean loadStage;

    @Getter
    private LinkedHashSet<Player> players = new LinkedHashSet<>();

    @Getter
    private Set<Entity> entitiesForRaid = new HashSet<>();

    static Gson gson = new Gson();

    public Raids(Player leader, RaidType type) {
        this.leader = leader;
        this.type = type;
        this.stage = 1;
        switch (type.getDifficulty()){
            case EASY -> this.maxDrop = 3;
            case MEDIUM ->  this.maxDrop = 5;
            case HARD -> this.maxDrop = 7;
        }
        this.timeStart = System.currentTimeMillis();
        this.players.add(leader);
        int slot = 3;
        inv = Bukkit.createInventory(null, 9, "§6Награда");
        for(DungeonDrop drop : selectDrops(DungeonDrop.getDrops(type), leader, type.getDifficulty())){
            inv.setItem(slot, new RPGItem().getRPGItem(drop.getId(), 0, drop.getRandomAmount(), 0,0,0,0,0,null));
            slot++;
        }
        raids.put(leader.getName(), this);
    }

    public List<DungeonDrop> selectDrops(List<DungeonDrop> allDrops, Player player, Difficulty diff) {

        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());

        int attempts = 20;


        Set<DungeonDrop> selected = new LinkedHashSet<>();

        for (int i = 0; i < attempts && selected.size() < this.maxDrop; i++) {

            DungeonDrop candidate = allDrops.get(new Random().nextInt(allDrops.size()));

            if(candidate.getChance(diff) != 0){
                double finalChance = calculateFinalChance(candidate, playerInfo, diff);
                if (new Random().nextDouble() < finalChance) {
                    selected.add(candidate);
                }
            }
        }

        if (selected.size() < this.maxDrop) {
            fillRemainingDrops(selected, allDrops, this.maxDrop, RaidManager.getRaidByPlayer(player).getType().getDifficulty());
        }

        return new ArrayList<>(selected);
    }

    private static double calculateFinalChance(DungeonDrop drop, playerInfo info, Difficulty diff) {
        double chance = drop.getChance(diff);

        /*
        if (drop.getRarity() == Rarity.LEGENDARY || drop.getRarity() == Rarity.EPIC) {
            chance *= info.rareMultiplier;
        }*/


        chance *= info.getLuck();


        return Math.min(chance, 1.0);
    }

    private static void fillRemainingDrops(
            Set<DungeonDrop> selected,
            List<DungeonDrop> allDrops,
            int maxDrops, Difficulty difficulty) {

        List<DungeonDrop> sortedByChance = allDrops.stream()
                .filter(d -> !selected.contains(d))
                .sorted((a, b) -> Double.compare(b.getChance(difficulty), a.getChance(difficulty)))
                .toList();
        int needed = maxDrops - selected.size();
        for (int i = 0; i < needed && i < sortedByChance.size(); i++) {
            selected.add(sortedByChance.get(i));
        }
    }
}

