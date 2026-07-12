package aeternum.Commands;

import aeternum.Aeternum;
import aeternum.Events.hidePlayers;
import aeternum.Quests.QuestBuilder;
import aeternum.inventories.PlayerInventories;
import aeternum.inventories.questsInventory;
import aeternum.inventories.raidInventory;
import aeternum.items.RPGItem;
import aeternum.items.recipesContainer;
import aeternum.mobs.MobManager;
import aeternum.players.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.time.Duration;
import java.util.Objects;

public class setLevel extends AbstractCommand {
    public setLevel() {
        super("setlevel");
    }

    public void execute(CommandSender sender, String label, String[] args) {
        Player p = (Player) sender;
        if(Objects.equals(args[0], "1")){
            hidePlayers.hide(p);
        }
        if(args[0] == "2"){
            for(Player player : Bukkit.getOnlinePlayers()){
                player.showPlayer(Aeternum.getInstance(), p);
            }
        }
    }
}