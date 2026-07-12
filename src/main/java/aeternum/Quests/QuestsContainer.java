package aeternum.Quests;

import aeternum.items.RPGItemContainer;
import lombok.Getter;
import org.bukkit.Material;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@Getter
public class QuestsContainer
{
    private static final Map<Integer, QuestsContainer> rpgquests = new HashMap<>();

    private int id;

    private String name;

    private String lore;

    private int rLevel;

    private int rQuest;

    private String reward;

    private String rInPQuest;

    private String cQuest;

    private int xp;

    private String enter_items;

    private int nextQuest;

    private String items;

    private String mobs;

    private String raid;

    private int type;

    private int giverNPC;
    private int takerNPC;
    private int idCollection;

    private QuestsContainer(ResultSet result) throws SQLException {
        this.id = result.getInt("id");
        this.name = result.getString("name");
        this.type = result.getInt("type");
        this.lore = result.getString("lore");
        this.rLevel = result.getInt("rLevel");
        this.rQuest = result.getInt("rQuest");
        this.nextQuest = result.getInt("nextQuest");
        this.raid = result.getString("raids");
        this.idCollection = result.getInt("idCollection");
        this.mobs = result.getString("mobs");
        this.items = result.getString("items");
        this.xp = result.getInt("xp");
        this.reward = result.getString("reward");
    }

    public static QuestsContainer getTemplate(int id) {
        return rpgquests.get(id);
    }


    public static void loadFromDB(ResultSet rs) throws SQLException {
        QuestsContainer template = new QuestsContainer(rs);
        rpgquests.put(template.getId(), template);
    }

}
