package aeternum.players;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.awt.*;
import java.util.Locale;

public class ActionBar
{
    public static void actionbar(Player p, int type, String messageto) {
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());

        String message = "";
        if (type == 0)
            message = "§c❤ §c§l" + Math.round(player.getHealth()) + "§7§l/§c§l" +  player.getMaxHealth() + "    §6§lXP " + player.getXp() + "§7§l/§6§l" + player.getLxp() + "    " + ChatColor.of("#fcb900") + player.getFocus() + "§7§l/§3§l" + player.getMaxFocus();
        if (type == 1)
            message = messageto;
        if (p.hasPotionEffect(PotionEffectType.UNLUCK) && type == 0)
            return;
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(message));
    }
}
