package aeternum.spells.runesPacket;

import aeternum.mobs.MobManager;
import aeternum.players.PlayerManager;
import aeternum.players.playerInfo;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.sql.SQLException;

public class lightAreaRunes {

    public static void defaultRune(Player p, Entity e) throws SQLException {
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());
        if(e == null) return;

        MobManager.damageMob((org.bukkit.entity.LivingEntity) e, 2, p, false);

    }
}
