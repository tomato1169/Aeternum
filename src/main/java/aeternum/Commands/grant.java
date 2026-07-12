package aeternum.Commands;

import aeternum.Aeternum;

import aeternum.Events.hidePlayers;
import aeternum.enums.RaidType;
import aeternum.items.RPGItem;

import aeternum.mobs.ActiveMob;
import aeternum.mobs.MobManager;
import aeternum.players.*;
import aeternum.players.raidScript.ranchRaid;
import aeternum.spells.SpellManager;
import aeternum.spells.cursed;
import aeternum.spells.enums.*;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;

import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;


public class grant extends AbstractCommand {

    public grant() {
        super("grant");
    }

    public void execute(CommandSender sender, String label, String[] args) {
        Player p = (Player)sender;
        if(args == null) {
            p.sendMessage("Нет данных");
        }
        Location target = p.getEyeLocation().add(p.getEyeLocation().getDirection().multiply(50));


        if(args[0].equals("2")){


            Map<Integer, List<String>> player = Bukkit.getOnlinePlayers().stream().collect(Collectors.groupingBy(Player::getLevel, Collectors.mapping(Player::getName, Collectors.toList())));
            ActiveMob maxHpMob = p.getNearbyEntities(10, 10, 10).stream()
                    .map(entity -> MobManager.getActiveMobs().get(entity.getUniqueId()))
                    .filter(mob -> mob != null && mob.getEntity() != null)
                    .max(Comparator.comparingDouble(ActiveMob::getCurrentMaxHealth))
                    .orElse(null);

            if (maxHpMob != null) {
                cursed.cursa(p, maxHpMob, 10000L);
            } else {
                p.sendMessage("§cРядом нет мобов!");
            }
        }
        if(args[0].equals("3")){
          playerInfo playerInfo = PlayerManager.getInstance().getPlayer(p.getName());
          playerInfo.setSkillpoint(15);
        }
        if(args[0].equals("4")){
            p.openInventory(Aeternum.getInstance().getInventorys().get("RANCH_HARD"));
        }
        if(args[0].equals("5")){
            LightningStrike lightning = p.getWorld().strikeLightning(p.getLocation().add(2,0,2));
            // Оставляем визуал

            Bukkit.getScheduler().runTaskLater(Aeternum.getInstance(), lightning::remove, 2L);
            // Скрываем молнию от других игроков (через пакеты)
            for (Player other : p.getWorld().getPlayers()) {
                if (!other.equals(p)) {
                    other.hideEntity(Aeternum.getInstance(), lightning);
                }
            }

            // Авто-удаление через 1 секунду
        }


        if (args[0].equals("6")) p.getInventory().addItem(new RPGItem().getRPGItem(Integer.parseInt(args[1]),Integer.parseInt(args[2]),1,1,1,1,1,1,PlayerManager.getInstance().getPlayer(p.getName())));
        if (args[0].equals("7")){
            Bukkit.broadcastMessage(PlayerManager.getInstance().getPlayer(p.getName()).getRaidDataCache().getActiveRaids().get(RaidType.RANCH_EASY).getTotalCompletions() + "");
        }
        if (args[0].equals("8")) p.teleport(new Location(Bukkit.getWorld("Tomato1169"), 10,10,10));
        if (args[0].equals("9")) SpellManager.castLightning(p, target);
        if (args[0].equals("10")) SpellManager.createLightningArea(p);
        if (args[0].equals("11")) SpellManager.castLightBall(p, target);
        if (args[0].equals("12")) SpellManager.createLightArea(p);
        if (args[0].equals("13")) SpellManager.castDarkBall(p, target);
        if (args[0].equals("14")) SpellManager.createDarkArea(p);

        if (args[0].equals("40")){
            Epicenter.createEpicenterEffect(p);

        }
    }

}
