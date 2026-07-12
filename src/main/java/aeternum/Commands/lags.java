package aeternum.Commands;

import aeternum.Aeternum;
import aeternum.inventories.raidInventory;
import aeternum.mob.RPGZombie;
import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.mobs.RPGMobContainer;
import aeternum.mobs.spawnMobs;
import aeternum.players.PlayerManager;
import aeternum.players.RaidManager;
import aeternum.players.Raids;
import com.infernalsuite.asp.api.exceptions.CorruptedWorldException;
import com.infernalsuite.asp.api.exceptions.NewerFormatException;
import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimeProperties;
import com.infernalsuite.asp.api.world.properties.SlimeProperty;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.WorldData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class lags extends AbstractCommand {
    public lags() {
        super("lags");
    }

    public void execute(CommandSender sender, String label, String[] args) throws SQLException, CorruptedWorldException, NewerFormatException, UnknownWorldException, IOException {
        PlayerManager.getInstance().getPlayer(sender.getName()).setLevel(Integer.parseInt(args[0]));


    }


}
