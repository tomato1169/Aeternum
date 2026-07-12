package aeternum.Commands;

import aeternum.inventories.PlayerInventories;
import aeternum.players.PlayerManager;
import com.infernalsuite.asp.api.exceptions.CorruptedWorldException;
import com.infernalsuite.asp.api.exceptions.NewerFormatException;
import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.sql.SQLException;

public class enchantInv extends AbstractCommand {
    public enchantInv() {
        super("enchant");
    }

    public void execute(CommandSender sender, String label, String[] args) {
        Player p = (Player)sender;
        p.openInventory(PlayerInventories.enchantInv(p));
    }

}