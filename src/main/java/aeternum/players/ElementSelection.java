package aeternum.players;

import aeternum.inventories.InventoryBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.*;

public class ElementSelection {

    private static final Map<Integer, int[]> SLOT_PATTERNS = new HashMap<>();

    static {
        SLOT_PATTERNS.put(4, new int[]{1, 3, 5, 7});
        SLOT_PATTERNS.put(3, new int[]{2, 4, 6});
        SLOT_PATTERNS.put(2, new int[]{3, 5});
        SLOT_PATTERNS.put(1, new int[]{4});

        SLOT_PATTERNS.put(5, new int[]{0, 2, 4, 6, 8});
        SLOT_PATTERNS.put(6, new int[]{1, 2, 4, 5, 7, 8});
        SLOT_PATTERNS.put(7, new int[]{0, 1, 3, 4, 5, 7, 8});
    }

    // Все 7 стихий
    public static final Map<Element, ElementData> ELEMENTS = new EnumMap<>(Element.class);

    static {
        ELEMENTS.put(Element.FIRE, new ElementData(
                Material.BLAZE_POWDER, "§6Огненная стихия",
                Arrays.asList("", "§7§lСпособности:", "    §7-Огненный шар", "    §7-Огненная область")
        ));

        ELEMENTS.put(Element.ICE, new ElementData(
                Material.SNOWBALL, "§bЛедяная стихия",
                Arrays.asList("", "§7§lСпособности:", "    §7-Ледяной шар", "    §7-Ледяная стена")
        ));

        ELEMENTS.put(Element.EARTH, new ElementData(
                Material.GRASS_BLOCK, "§aЗемляная стихия",
                Arrays.asList("", "§7§lСпособности:", "    §7-Каменный шип", "    §7-Землетрясение")
        ));

        ELEMENTS.put(Element.AIR, new ElementData(
                Material.FEATHER, "§fВоздушная стихия",
                Arrays.asList("", "§7§lСпособности:", "    §7-Воздушный толчок", "    §7-Торнадо")
        ));

        ELEMENTS.put(Element.DARK, new ElementData(
                Material.OBSIDIAN, "§8Тёмная стихия",
                Arrays.asList("", "§7§lСпособности:", "    §7-Теневой удар", "    §7-Портал тьмы")
        ));

        ELEMENTS.put(Element.LIGHT, new ElementData(
                Material.GLOWSTONE, "§eСветлая стихия",
                Arrays.asList("", "§7§lСпособности:", "    §7-Световая вспышка", "    §7-Исцеление")
        ));

        ELEMENTS.put(Element.LIGHTNING, new ElementData(
                Material.LIGHTNING_ROD, "§bСтихия молнии",
                Arrays.asList("", "§7§lСпособности:", "    §7-Молния", "    §7-Электрошок")
        ));
    }

    public static Inventory createSelection(Player player) {

        List<Element> chosenElements = getChosenElements(player);
        playerInfo playerInfo = PlayerManager.getInstance().getPlayer(player.getName());


        int selectionStage = determineStage(chosenElements.size());


        List<Element> availableElements = getAvailableForStage(chosenElements, selectionStage);

        int[] slots = getSlotsForCount(availableElements.size());

        InventoryBuilder builder = new InventoryBuilder()
                .size(9)
                .title("§6Выбор стихии:")
                .setPlayer(player);

        for (int i = 0; i < availableElements.size(); i++) {
            if (i >= slots.length) {
                if (i >= 9) break;
                addElementToBuilder(builder, i, availableElements.get(i));
            } else {
                addElementToBuilder(builder, slots[i], availableElements.get(i));
            }
        }

        return builder.buildForPlayer(player);
    }

    private static void addElementToBuilder(InventoryBuilder builder, int slot, Element element) {
        ElementData data = ELEMENTS.get(element);
        if (data != null) {
            builder.customItem(slot, data.material, data.name, data.lore, null);
        }
    }

    private static int[] getSlotsForCount(int count) {
        int[] slots = SLOT_PATTERNS.get(count);
        if (slots == null) {
            slots = generateDefaultSlots(count);
        }
        return slots;
    }

    private static int[] generateDefaultSlots(int count) {
        int[] slots = new int[count];
        if (count == 1) {
            slots[0] = 4;
        } else {
            int startSlot = (9 - count) / 2;
            for (int i = 0; i < count; i++) {
                slots[i] = startSlot + i;
            }
        }
        return slots;
    }

    private static int determineStage(int chosenCount) {
        return switch (chosenCount) {
            case 0 -> 1;
            case 1 -> 2;
            case 2 -> 3;
            default -> 4;
        };
    }

    static List<Element> getAvailableForStage(List<Element> chosen, int stage) {
        List<Element> availableElements = new ArrayList<>(Arrays.asList(
                Element.FIRE, Element.ICE, Element.EARTH, Element.AIR
        ));

        availableElements.removeAll(chosen);

        int elementsToShow = getElementsToShow(stage);

        if (availableElements.size() <= elementsToShow) {
            return availableElements;
        } else {
            return availableElements.subList(0, elementsToShow);
        }
    }

    private static int getElementsToShow(int stage) {
        return switch (stage) {
            case 1 -> 4;
            case 2 -> 3;
            case 3 -> 2;
            default -> 0;
        };
    }

    static List<Element> getChosenElements(Player player) {
        return PlayerManager.getInstance().getPlayer(player.getName()).getElements();
    }


    public enum Element { FIRE, ICE, EARTH, AIR, DARK, LIGHT, LIGHTNING }

    record ElementData(Material material, String name, List<String> lore) {
    }
}