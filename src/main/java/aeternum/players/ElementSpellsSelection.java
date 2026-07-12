package aeternum.players;

import aeternum.inventories.InventoryBuilder;
import aeternum.spells.runesStats.SpellType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.stream.Collectors;

public class ElementSpellsSelection
{

    private static final Map<Integer, InventoryConfig> CONFIG = new HashMap<>();

    static {
        CONFIG.put(0, new InventoryConfig(9, new int[]{4}, new int[]{}, 4));

        CONFIG.put(1, new InventoryConfig(18, new int[]{3, 5}, new int[]{13}, 17));

        CONFIG.put(2, new InventoryConfig(18, new int[]{1, 3, 5, 7}, new int[]{11, 15}, 17));

        CONFIG.put(3, new InventoryConfig(36, new int[]{0, 2, 12, 14, 6, 8}, new int[]{10, 22, 16}, 35));

        CONFIG.put(4, new InventoryConfig(36, new int[]{0, 2, 6, 8, 18, 20, 24, 26}, new int[]{10, 16, 28, 34}, 35));

        CONFIG.put(5, new InventoryConfig(36, new int[]{0,2,6,8,18,20,24,26,12,14}, new int[]{10,16,28,34,22}, 35));

        CONFIG.put(6, new InventoryConfig(54, new int[]{0,2,6,8,18,20,24,26,36,38,42,44}, new int[]{10,16,28,34,46,52}, 53));

        CONFIG.put(7, new InventoryConfig(54, new int[]{0,2,6,8,18,20,24,26,36,38,42,44,30,32}, new int[]{10,16,28,34,46,52,40}, 53));
    }

    public static final Map<Spells, SpellsElementData> SPELLS_ELEMENT = new EnumMap<>(Spells.class);

    static {
        SPELLS_ELEMENT.put(Spells.FIREBALL, new SpellsElementData(ElementSelection.Element.FIRE, SpellType.PROJECTILE,
                Material.FIRE_CHARGE, "§4Огненный шар",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает огненный шар", "§7и при попадании поджигает цель"), Spells.FIREBALL
        ));

        SPELLS_ELEMENT.put(Spells.FIREAREA, new SpellsElementData(ElementSelection.Element.FIRE, SpellType.AREA,
                Material.BLAZE_POWDER, "§4Огненная стена",
                Arrays.asList("", "§7Базовая версия способности", "§7создает огненную стену перед игроком", "§7существо, которое находится на стене, получает урон"),
                Spells.FIREAREA
        ));

        SPELLS_ELEMENT.put(Spells.ICEBALL, new SpellsElementData(ElementSelection.Element.ICE, SpellType.PROJECTILE,
                Material.SNOWBALL, "§bЛедяной шар",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает шар в направлении взгляда", "§7Замедляет скорость атаки цели."),
                Spells.ICEBALL
        ));
        SPELLS_ELEMENT.put(Spells.ICEAREA, new SpellsElementData(ElementSelection.Element.ICE, SpellType.AREA,
                Material.ICE, "§bЛедяная область",
                Arrays.asList("", "§7Базовая версия способности", "§7создает область, в которой", "§7Замедляет скорость атаки и передвижение существ"),
                Spells.ICEAREA
        ));
        SPELLS_ELEMENT.put(Spells.EARTHBALL, new SpellsElementData(ElementSelection.Element.EARTH, SpellType.PROJECTILE,
                Material.COARSE_DIRT, "§2Земляной шар",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает снаряд в направлении взгляда", "§7и притягивает существ к снаряду, нанося урон."),
                Spells.EARTHBALL
        ));

        SPELLS_ELEMENT.put(Spells.EARTHSPIKE, new SpellsElementData(ElementSelection.Element.EARTH, SpellType.AREA,
                Material.COARSE_DIRT, "§2Земляной шип",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает шип в направлении взгляда", "§7отталкивая всех существ на пути"),
                Spells.EARTHSPIKE
        ));

        SPELLS_ELEMENT.put(Spells.AIRBALL, new SpellsElementData(ElementSelection.Element.AIR, SpellType.PROJECTILE,
                Material.COARSE_DIRT, "§fШар воздуха",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает снаряд в направлении взгляда", "§7этот снаряд проходит всех существ на своем пути", "урон снижается за каждого задетого"),
                Spells.AIRBALL
        ));

        SPELLS_ELEMENT.put(Spells.AIRAREA, new SpellsElementData(ElementSelection.Element.AIR, SpellType.AREA,
                Material.COARSE_DIRT, "§fОбласть ветра",
                Arrays.asList("", "§7Базовая версия способности", "§7Создает циклон воздуха", "§7притягивая всех существ к центру"),
                Spells.AIRAREA
        ));

        SPELLS_ELEMENT.put(Spells.DARKBALL, new SpellsElementData(ElementSelection.Element.DARK, SpellType.PROJECTILE,
                Material.COARSE_DIRT, "§8Шар тьмы",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает снаряд", "§7который блокирует восстановление здоровья"),
                Spells.DARKBALL
        ));

        SPELLS_ELEMENT.put(Spells.DARKAREA, new SpellsElementData(ElementSelection.Element.DARK, SpellType.AREA,
                Material.COARSE_DIRT, "§8Темная зона",
                Arrays.asList("", "§7Базовая версия способности", "§7создает область", "§7в которой у существ уменьшается глич эффект"),
                Spells.DARKAREA
        ));

        SPELLS_ELEMENT.put(Spells.LIGHTBALL, new SpellsElementData(ElementSelection.Element.LIGHT, SpellType.PROJECTILE,
                Material.COARSE_DIRT, "§6Шар света",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает снаряд", "§7накладывает ослепление цели"),
                Spells.LIGHTBALL
        ));

        SPELLS_ELEMENT.put(Spells.LIGHTAREA, new SpellsElementData(ElementSelection.Element.LIGHT, SpellType.AREA,
                Material.COARSE_DIRT, "§6Лучезарность",
                Arrays.asList("", "§7Базовая версия способности", "§7создает область", "§7в которой существа промахиваются"),
                Spells.LIGHTAREA
        ));

        SPELLS_ELEMENT.put(Spells.LIGHTNING, new SpellsElementData(ElementSelection.Element.LIGHTNING, SpellType.PROJECTILE,
                Material.COARSE_DIRT, "§eМолния",
                Arrays.asList("", "§7Базовая версия способности", "§7запускает снаряд", "§7выжигая ману цели"),
                Spells.LIGHTNING
        ));

        SPELLS_ELEMENT.put(Spells.LIGHTNINGAREA, new SpellsElementData(ElementSelection.Element.LIGHTNING, SpellType.AREA,
                Material.COARSE_DIRT, "§eГромовой круг",
                Arrays.asList("", "§7Базовая версия способности", "§7выжигает ману в радиусе"),
                Spells.LIGHTNINGAREA
        ));

    }

    public static Inventory streakSpell(Player p, Spells spell){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(p.getName());
        SpellsElementData data = SPELLS_ELEMENT.get(spell);
        InventoryBuilder builder = new InventoryBuilder().size(54).title("Способность: " + data.name)
                .setPlayer(p);

        builder.customItem(4, data.material, data.name, data.lore, null);

        int i = 37;

        for(String str : playerInfo.getAbilityButtons().keySet()){
            builder.dynamicItem(i, player -> spellStreak(p, str));
            i++;
        }
        builder.customItem(22, Material.AIR, null, null, null);
        builder.customItem(45, Material.WRITABLE_BOOK, "§6Назад", List.of("", "§7Позволяет вернуться в прошлый инвентарь"), null);

        return builder.buildForPlayer(p);
    }


    public static Inventory createSelection(Player player) {
        List<ElementSelection.Element> chosenElements = ElementSelection.getChosenElements(player);
        int elementCount = chosenElements.size();

        InventoryConfig config = CONFIG.get(elementCount);
        if (config == null) {
            throw new IllegalStateException("Не найдена конфигурация для " + elementCount + " стихий");
        }

        InventoryBuilder builder = new InventoryBuilder()
                .size(config.size)
                .title("§6Способности: ")
                .setPlayer(player);
        if(elementCount == 0){
            if(isElementOpen(player))
                builder.customItem(config.allElements, Material.BOOK, "§6Выбор стихий", List.of("", "§6Тут можно выбрать стихии!"), null);
        }else {
            List<Spells> allSpells = getAllSpells(chosenElements);
            if(isElementOpen(player))
                builder.customItem(config.allElements, Material.BOOK, "§6Выбор стихий", List.of("", "§6Тут можно выбрать стихии!"), null);

            for (int i = 0; i < Math.min(allSpells.size(), config.spellSlots.length); i++) {
                Spells spell = allSpells.get(i);
                SpellsElementData data = SPELLS_ELEMENT.get(spell);
                if (data != null) {
                    builder.customItem(config.spellSlots[i], data.material, data.name, data.lore, null);
                }
            }

            for (int i = 0; i < Math.min(chosenElements.size(), config.elementSlots.length); i++) {
                ElementSelection.Element element = chosenElements.get(i);
                ElementSelection.ElementData elementData = ElementSelection.ELEMENTS.get(element);
                if (elementData != null) {
                    builder.customItem(config.elementSlots[i],
                            elementData.material(),
                            elementData.name(),
                            elementData.lore(), null);
                }
            }
        }
        return builder.buildForPlayer(player);

    }

    public static boolean isElementOpen(Player p){
        playerInfo info = PlayerManager.getInstance().getPlayer(p.getName());
        List<ElementSelection.Element> chosenElements = ElementSelection.getChosenElements(p);

        switch (chosenElements.size()){
            case 0 -> {
                return true;
            }
            case 1 -> {
                if(info.getLevel() >= 5) return true;
            }
            case 2 -> {
                if(info.getLevel() >= 10) return true;
            }
        }

        return false;
    }

    public static ItemStack spellStreak(Player p, String streak){
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(p.getName());
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        String withDashes = streak.chars()
                .mapToObj(c -> c == 'R' ? "Right" : "Left")
                .collect(Collectors.joining("-"));

        meta.setDisplayName("§6" + withDashes);
        if(playerInfo.getAbilityButtons().get(streak) != null){
            item = ItemStack.of(Material.ENCHANTED_BOOK);
            SpellsElementData data = SPELLS_ELEMENT.get(playerInfo.getAbilityButtons().get(streak));
            meta.setLore(List.of("", data.name));
        }
        item.setItemMeta(meta);
        return item;
    }

    private static List<Spells> getAllSpells(List<ElementSelection.Element> elements) {
        return elements.stream()
                .flatMap(element -> getSpellsForElement(element).stream())
                .collect(Collectors.toList());
    }

    private static List<Spells> getSpellsForElement(ElementSelection.Element element) {
        return switch (element) {
            case FIRE -> List.of(Spells.FIREBALL, Spells.FIREAREA);
            case ICE -> List.of(Spells.ICEBALL, Spells.ICEAREA);
            case EARTH -> List.of(Spells.EARTHBALL, Spells.EARTHSPIKE);
            case AIR -> List.of(Spells.AIRBALL, Spells.AIRAREA);
            case DARK -> List.of(Spells.DARKBALL, Spells.DARKAREA);
            case LIGHT -> List.of(Spells.LIGHTBALL, Spells.LIGHTAREA);
            case LIGHTNING -> List.of(Spells.LIGHTNING, Spells.LIGHTNINGAREA);
        };
    }

    private record InventoryConfig(int size, int[] spellSlots, int[] elementSlots, int allElements) {}


    public enum Spells { JUMP, FIREBALL, FIREAREA, FIREBUFF, ICEBALL,ICEAREA, ICEBUFF, EARTHBALL, EARTHSPIKE, EARTHBUFF, AIRBALL, AIRAREA, AIRBUFF, DARKBALL, DARKAREA, DARKBUFF,  LIGHTBALL, LIGHTAREA, LIGHTBUFF, LIGHTNING, LIGHTNINGAREA, LIGHTNINGBUFF }

    public record SpellsElementData(ElementSelection.Element element, SpellType spellType, Material material, String name, List<String> lore, Spells spell) {

    }
}
