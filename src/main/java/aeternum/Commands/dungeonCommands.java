package aeternum.Commands;

import aeternum.Aeternum;
import aeternum.WorldUtils;
import aeternum.enums.RaidType;
import aeternum.inventories.raidInventory;
import aeternum.players.*;
import com.infernalsuite.asp.api.exceptions.CorruptedWorldException;
import com.infernalsuite.asp.api.exceptions.NewerFormatException;
import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimeProperties;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.nio.Buffer;
import java.sql.SQLException;
import java.util.Objects;

public class dungeonCommands extends AbstractCommand{

    public dungeonCommands(){
        super("dungeon");
    }

    public void execute(CommandSender sender, String label, String[] args){
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cЭта команда только для игроков!");
            return;
        }

        Player p = (Player) sender;
        playerInfo player = PlayerManager.getInstance().getPlayer(p.getName());

        if (player == null) {
            p.sendMessage("§cОшибка загрузки данных игрока!");
            return;
        }

        if (args.length == 0) {
            showHelp(p);
            return;
        }

        String subCommand = args[0].toLowerCase();

        try {
            switch (subCommand) {
                case "invite", "i" -> handleInvite(p, args);

                case "accept", "a" -> handleAccept(p, player);


                case "overview", "o" -> handleOverview(p);

                case "start", "s" -> handleStart(p);


                case "end", "e" -> handleEnd(p);

                case "create", "c" ->  p.openInventory(raidInventory.raids(p));

                case "next", "x" -> nextStage(p);
            }
        } catch (Exception e) {
            p.sendMessage("§cПроизошла ошибка при выполнении команды!");
            e.printStackTrace();
        }
    }

    private void showHelp(Player p) {
        p.sendMessage(WorldUtils.worldName() + " §2Команды походов:");
        p.sendMessage("§6/dungeon create §7- открыть меню с походами");
        p.sendMessage("§6/dungeon invite <игрок> §7- пригласить игрока");
        p.sendMessage("§6/dungeon accept §7- принять приглашение");
        p.sendMessage("§6/dungeon overview §7- информация о походе");
        p.sendMessage("§6/dungeon next §7- начать следующую стадия");
        p.sendMessage("§6/dungeon start §7- начать поход");
        p.sendMessage("§6/dungeon end §7- закончить поход");
    }

    private void nextStage(Player p){
        Raids raid = RaidManager.getRaidByPlayer(p);
        if (raid == null || raid.getLeader() != p) {
            p.sendMessage(WorldUtils.worldName() + " §cВы не лидер похода!");
            return;
        }
        if(!raid.isActive()){
            return;
        }
        if(!raid.isLoadStage()){

                    RaidManager.checkStageCompletion(raid);
                }


    }

    private void handleInvite(Player p, String[] args) {
        if (args.length < 2) {
            p.sendMessage(WorldUtils.worldName() + " §cИспользуйте: /dungeon invite <игрок>");
            return;
        }

        Raids raid = RaidManager.getRaidByPlayer(p);
        if (raid == null || raid.getLeader() != p) {
            p.sendMessage(WorldUtils.worldName() + " §cВы не лидер похода!");
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            p.sendMessage(WorldUtils.worldName() + " §cИгрок не найден или оффлайн!");
            return;
        }
        if(RaidManager.getRaidByPlayer(target) != raid){
            p.sendMessage(WorldUtils.worldName() + " §cИгрок уже находится в походе!");
            return;
        }

        if (raid.getPlayers().contains(target)) {
            p.sendMessage(WorldUtils.worldName() + " §cИгрок уже в вашем походе!");
            return;
        }

        playerInfo targetInfo = PlayerManager.getInstance().getPlayer(target.getName());
        if (targetInfo != null) {
            targetInfo.setPlayerInvite(p);
            p.sendMessage(WorldUtils.worldName() + " §2Вы пригласили: §6" + target.getName());
            target.sendMessage(WorldUtils.worldName() + " §2Вас пригласили в поход: §6" + p.getName());
            target.sendMessage("§a/dungeon accept §7- принять приглашение");
        }
    }

    private void handleAccept(Player p, playerInfo player) {
        Player inviter = player.getPlayerInvite();
        if (inviter == null || !inviter.isOnline()) {
            p.sendMessage(WorldUtils.worldName() + " §cУ вас нет активных приглашений!");
            return;
        }

        Raids raid = RaidManager.getRaidByPlayer(inviter);
        if (raid == null) {
            p.sendMessage(WorldUtils.worldName() + " §cПриглашение устарело!");
            return;
        }

        if (raid.getPlayers().size() >= 4) {
            p.sendMessage(WorldUtils.worldName() + " §cПоход уже заполнен!");
            return;
        }

        p.sendMessage(WorldUtils.worldName() + " §2Вы приняли приглашение!");
        raid.getPlayers().add(p);

        for (Player member : raid.getPlayers()) {
            if (!member.equals(p)) {
                member.sendMessage(WorldUtils.worldName() + " §6" + p.getName() + " §2присоединился к походу!");
            }
        }

        player.setPlayerInvite(null);
    }

    private void handleStart(Player p){
        Raids raid = RaidManager.getRaidByPlayer(p);
        if (raid == null || raid.getLeader() != p) {
            p.sendMessage(WorldUtils.worldName() + " §cВы не лидер похода!");
            return;
        }
        if(PlayerManager.getInstance().getPlayer(p.getName()).getTrainingStage() == 5){
            PlayerManager.getInstance().getPlayer(p.getName()).setTrainigRaid(true);
        }
        RaidManager.startRaid(raid);
    }

    private void handleEnd(Player p) {
        Raids raid = RaidManager.getRaidByPlayer(p);
        if (raid == null || raid.getLeader() != p) {
            p.sendMessage(WorldUtils.worldName() + " §cВы не лидер похода!");
            return;
        }
        if(!raid.isActive()){
            for(Player member : raid.getPlayers()){
                member.sendMessage("Рейд был отменен!");
            }
            RaidManager.deleteRaid(raid);
        }
        if(PlayerManager.getInstance().getPlayer(p.getName()).isTrainigRaid()){
            PlayerManager.getInstance().getPlayer(p.getName()).setTrainingStage(6);
        }
        if(RaidManager.isEnd(raid)){
            RaidManager.raidEnd(raid);
        }else{
            for (Player member : raid.getPlayers()) {
                member.sendMessage(WorldUtils.worldName() + " §6Поход завершён не удачно!");
             }
            RaidManager.deleteRaid(raid);
        }
    }

    private void handleOverview(Player p) {
        Raids raid = RaidManager.getRaidByPlayer(p);
        if (raid == null) {
            p.sendMessage(WorldUtils.worldName() + " §cВы не в походе!");
            return;
        }

        p.sendMessage("§6=== ИНФОРМАЦИЯ О ПОХОДЕ ===");
        p.sendMessage("§7Лидер: §f" + raid.getLeader().getName());
        p.sendMessage("§7Участники: §f" + raid.getPlayers().size() + "/4");

        StringBuilder members = new StringBuilder("§7Состав: ");
        for (Player member : raid.getPlayers()) {
            members.append(member.getName()).append(", ");
        }
        p.sendMessage(members.substring(0, members.length() - 2));

        p.sendMessage("§7Статус: " + (raid.isActive() ? "§aАктивен" : "§6Ожидание"));
    }
}
