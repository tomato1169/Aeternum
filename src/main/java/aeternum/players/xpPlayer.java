package aeternum.players;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import lombok.Data;
import org.bukkit.Particle;

import java.util.List;

@Data
public class xpPlayer
{
    private transient playerInfo playerInfo;
    private long
            xp = 0;
    private long lxp;
    private int level = 1;
    private int skillpoint = 0;

    public static xpPlayer fromJson(playerInfo player, String json) {
        try {
            xpPlayer result = Aeternum.getInstance().getGson().fromJson(json, xpPlayer.class);
            result.playerInfo = player;
            return result;
        } catch (JsonSyntaxException e) {
            xpPlayer fallback = new xpPlayer();
            fallback.playerInfo = player;
            fallback.lxp = Levels.getXpToNextLevel(player);
            return fallback;
        }
    }

    public void setLevel(int amount) {
        this.level = amount;
        this.lxp = Levels.getXpToNextLevel(this.playerInfo);
        this.playerInfo.getPlayer().setLevel(this.level);

    }

    private void addXP(int xpup) {
        this.xp = this.xp + xpup;
        this.playerInfo.getPlayer().sendMessage(WorldUtils.worldName() + " §6+" + xpup);
        if(this.xp >= this.lxp){
            PLevelUp();
        }
    }


    private void PLevelUp() {
        this.level++;
        this.skillpoint++;
        this.playerInfo.getPlayer().sendMessage("" + this.level + ""  );
        this.playerInfo.getPlayer().sendTitle("" + this.level + "" , "", 7, 50, 15);
        this.playerInfo.getPlayer().getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, this.playerInfo.getPlayer().getLocation(), 50, 0.0D, 0.5D, 0.0D, 0.15D);
        this.playerInfo.getPlayer().setLevel(this.level);
        questsPlayer.updateStatus(this.playerInfo);
        this.xp = this.xp - this.lxp;
        if (this.level >= 15 && this.playerInfo.getElements().size() == 3){
            List<ElementSelection.Element> list = List.of(ElementSelection.Element.ICE, ElementSelection.Element.FIRE, ElementSelection.Element.EARTH, ElementSelection.Element.AIR);
            this.playerInfo.getElements().addAll(list.stream().filter(element -> !this.playerInfo.getElements().contains(element)).toList());
        }
    }

}
