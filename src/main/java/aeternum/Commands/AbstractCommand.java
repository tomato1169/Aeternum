package aeternum.Commands;

import aeternum.Aeternum;
import com.infernalsuite.asp.api.exceptions.CorruptedWorldException;
import com.infernalsuite.asp.api.exceptions.NewerFormatException;
import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.sql.SQLException;

public abstract class AbstractCommand implements CommandExecutor {
    public AbstractCommand(String command) {
        PluginCommand pluginCommand = Aeternum.getInstance().getCommand(command);
        if (pluginCommand != null)
            pluginCommand.setExecutor(this);
    }

    public abstract void execute(CommandSender paramCommandSender, String paramString, String[] paramArrayOfString) throws SQLException, CorruptedWorldException, NewerFormatException, UnknownWorldException, IOException;

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        try {
            execute(sender, label, args);
        } catch (SQLException | CorruptedWorldException | NewerFormatException | UnknownWorldException | IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }
}
