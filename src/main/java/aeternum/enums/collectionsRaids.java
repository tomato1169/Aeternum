package aeternum.enums;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.MatchResult;
import java.util.stream.Collectors;

@Getter
public enum collectionsRaids
{
    HORN(46,RaidType.RANCH,0,"§6Рог быка", Material.GOAT_HORN, List.of("", "§7§lДостаточно крепкий...", "§7§lЧуть было не пробил мой живот")),
    FEATHER(45,RaidType.RANCH,1, "§6Перо петуха", Material.FEATHER, List.of("", "§7§lОстрее моего клинка")),
    SKIN_KABANA(47,RaidType.RANCH,2, "§6Кожа свиньи", Material.LEATHER, List.of("", "§7§lНе похожа на шкуру обычной хрюшки")),
    FARMER_NOTE(48,RaidType.RANCH,3,"§6Странная бумажка", Material.PAPER, List.of("", "§7§lСтранные символы начертанные кровью...")),
    TOOTH(56,RaidType.FOREST,1,"§6Зуб волка", Material.IRON_INGOT, List.of("", "Довольно крепкий")),
    TOOTH_SHARP(58,RaidType.FOREST, 2, "§6Острый клык", Material.IRON_INGOT, List.of("", "§6§lВырвал его у волка")),
    EMBLEM(57,RaidType.FOREST,3, "§6Эмблема", Material.IRON_BLOCK, List.of("", "§6§lНа ней изображен золотой орел", "§6§lИнтересно, что он означает")),
    HEAD_OGR(59,RaidType.FOREST,4, "§6Голова огра", Material.ZOMBIE_HEAD, List.of("", "§6§lСвежая...")),
    STRANGE_STONE(60,RaidType.FOREST,5, "§6Странный камень", Material.STONE, List.of("", "§6§lОн пульсирует")),
    Spider_RAW(70, RaidType.CAVE, 1,"§6", Material.RABBIT_FOOT, List.of()),
    COBWEB(73, RaidType.CAVE,2,"=", Material.COBWEB, List.of()),
    MADMAN_EYE(71,RaidType.CAVE,3,"", Material.SPIDER_EYE,List.of()),
    SLIME_DROP(72,RaidType.CAVE,4,"", Material.SLIME_BALL, List.of()),
    GUARDIAN_SHARD(74,RaidType.CAVE,5,"", Material.COBBLESTONE, List.of());



    private int idItem;
    private RaidType type;
    private int position;
    private String name;
    private ItemStack item;

    private static final Map<Integer, collectionsRaids> ID_MAP;

    collectionsRaids(int idItem, RaidType type, int position, String name, Material material, List<String> lore){
        this.idItem = idItem;
        this.type = type;
        this.position = position;
        this.name = name;
        this.item = createItemStack(material, name, lore);
    }

    static {
        ID_MAP = java.util.Arrays.stream(values())
                .collect(Collectors.toMap(collectionsRaids::getIdItem, Function.identity()));
    }

    private ItemStack createItemStack(Material material, String displayName, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(displayName);
        meta.setLore(lore);

        item.setItemMeta(meta);
        return item;
    }
    public static collectionsRaids getItemById(int id) {
        return ID_MAP.get(id);
    }

    public static List<collectionsRaids> getFullItems(int dungeonId){
        return Arrays.stream(values()).filter(collectionsRaids -> collectionsRaids.getType().getId() == dungeonId).collect(Collectors.toList());
    }
}
