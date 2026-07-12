package aeternum.DataBase;

import aeternum.Aeternum;
import aeternum.Quests.QuestBuilder;
import aeternum.Quests.QuestsContainer;
import aeternum.items.RPGItemContainer;
import aeternum.items.recipesContainer;
import aeternum.mobs.RPGMobContainer;
import aeternum.npc.RPGShopContainer;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseGetter {

    public void loadMobs() {
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM mobs WHERE id=? WHERE name=?")) {
            ResultSet res = ps.executeQuery("SELECT * FROM mobs");
            while (res.next()) {
                int id = res.getInt("id");
                String name = res.getString("name");
                Bukkit.getLogger().info("" + id + "/" + name);
                RPGMobContainer.loadFromDB(res);
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void loadItems() {
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM items WHERE id=? WHERE name=?")) {
            ResultSet res = ps.executeQuery("SELECT * FROM items");
            while (res.next()) {
                int id = res.getInt("id");
                String name = res.getString("name");
                Bukkit.getLogger().info("" + id + "/" + name);
                RPGItemContainer.loadFromDB(res);
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void loadQuests() {
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM quests WHERE id=?")) {
            ResultSet res = ps.executeQuery("SELECT * FROM quests");
            while (res.next()) {
                int id = res.getInt("id");
                String name = res.getString("name");
                Bukkit.getLogger().info("" + id + "/" + name);
                QuestsContainer.loadFromDB(res);
                new QuestBuilder(id);
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void loadShop() {
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM shop WHERE id=?")) {
            ResultSet res = ps.executeQuery("SELECT * FROM shop");
            while (res.next()) {
                RPGShopContainer.loadFromDB(res);
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public void loadRecipes() {
        try(Connection connection = Aeternum.dataBaseConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM recipes WHERE id=?")) {
            ResultSet res = ps.executeQuery("SELECT * FROM recipes");
            while (res.next()) {
                recipesContainer.loadFromDB(res);
                int id = res.getInt("id");
                Bukkit.getLogger().info("Рецепт: " + id);
            }
            res.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

}
