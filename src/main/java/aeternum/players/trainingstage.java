package aeternum.players;

import aeternum.Aeternum;
import aeternum.inventories.InventoryBuilder;
import aeternum.items.RPGItem;
import aeternum.mobs.MobManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.List;

public class trainingstage
{
    public static Inventory talkNPC(Player player){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());
        int stage = playerInfo.getTrainingStage();
        InventoryBuilder builder = new InventoryBuilder().title("§6Обучение").size(9);
        switch (stage){
            case 1 -> builder.customItem(4, Material.BOOK, "Обучение: Стихии", List.of("Чтобы выбрать свою первую стихию.", "Зайди в инвентарь и в крафте выбери предмет \"Информация о персонаже\"" +
                    "Кликни на способности, выбери одну.", "Следующие выборы стихий открываются на 10,17,25 уровне"
            , "Для того чтобы использовать способность ее нужно назначить на определенный стрик.", "Перейдите в тот же инвентарь и нажмите на появивщуюся способность",
                            "Выберите подходящий стрик.", "Стрики состоят из правого(R) и левого(L) клика.", "Чтобы использовать способности вы должны взять в руку предмет на котором считаются клики, и повторить комбинацию"), null);
            case 2 -> builder.customItem(4, Material.BOOK, "Обучение: Передвижение", List.of("У вас доступна базовая способность: Прыжок", "Для ее использования нажмите F"), null);
            case 3 -> builder.customItem(4, Material.BOOK, "Обучение: Улучшение", List.of("Чтобы заточить предмет введи команду /enchant", "В центр инвентаря нужно положить предмет который вы хотите улучшить" +
                    "В 4 свободных слота нужно положить камни улучшения", "После того как все условия будут выполнены, нажмите на предмет \"Улучшить\"", "Камни улучшения разделены на 4 уровня, каждый камень добавляет свой шанс на улучшение"
            , "В случае провала, предмет ломается!", "Чтобы он не сломался нужно использовать специальный предмет предотвращающий поломку"), null);
            case 4 -> builder.customItem(4, Material.BOOK, "Обучение: Руны", List.of("Чтобы применить руну для способности", "Перейдите в тот же инвентарь что и при выборе стрика"
                    , "В пустую ячейку положить руну", "Руны могут менять способность"
                    , "Добавлять урон, уменьшать перезарядку. А так-же менять механику способности."), null);
            case 5 -> builder.customItem(4, Material.BOOK, "Обучение: Походы", List.of("Чтобы начать поход введите команду /dungeon inv", "В отрывшемся окне нажмите на открытый данж."
                    , "Дальше выберите сложность, следующая сложность открывается по уровню и трем прохождениям прошлой сложности"
                    , "После того как вы получите сообщение, что поход создан", "К вам могут присоединится или вы можете пригласить до 3 человек.", "Когда вы будете готовы начать поход, введите команду /dungeon start(/d s)",
                    "Чтобы начать следующую стадию в походе, вы должны завершить текущую стадия и кликнуть на нпс или же ввести команду /dungeon next(/d x)",
                    "Чтобы покинуть поход, введите /dungeon end(/d e), ее нужно вводить даже если вы успешно завершили поход!!!"), null);


        }
        return builder.buildForPlayer(player);
    }

    public static void stageTwo(Player player){
        playerInfo p = PlayerManager.getInstance().getPlayer(player.getName());
        p.setTrainingStage(2);
        player.getInventory().addItem(new RPGItem().getRPGItem(0,0,1,0,0,0,0,0,null));
        LivingEntity ent = (LivingEntity) MobManager.spawnMob(0, new Location(Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld(), 2,1,-17),1);
        LivingEntity ent1 = (LivingEntity) MobManager.spawnMob(0, new Location(Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld(), 12,1,-17),1);
        for(Player player1 : Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld().getPlayers()){
            if(player1 != player){
                player1.hideEntity(Aeternum.getInstance(), ent);
                player1.hideEntity(Aeternum.getInstance(), ent1);
            }
        }

        ent.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
        ent1.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
    }

    public static void spawnNPC(playerInfo p, int stage){
        Entity ent;
        if(stage == 1){
            ent = MobManager.spawnNPC(new Location(Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld(), 7, 0, -6), 1, true, null);
        }else {
            ent = MobManager.spawnNPC(new Location(Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld(), 7, 0, -24), 1, true, null);
        }
        for(Player player1 : Aeternum.getInstance().getRaidWorlds().getFirst().getBukkitWorld().getPlayers()){
            if(player1 != p.getPlayer()){
                player1.hideEntity(Aeternum.getInstance(), ent);
            }
        }
        p.setNpcForTrainig(ent);
    }
}
