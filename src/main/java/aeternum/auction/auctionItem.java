package aeternum.auction;

import aeternum.players.DateUtils;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Collectors;


@Getter
public class auctionItem {
    private final UUID auctionId;
    private final ItemStack item;
    private final Player seller;
    private final Integer price;
    private final String date;
    private int position;

    @Getter
    private static final HashMap<UUID , auctionItem> items = new HashMap<>();

    public auctionItem(ItemStack item, int position, Player seller, Integer price, String date) {
        this.item = item;
        this.auctionId = UUID.randomUUID();
        this.seller = seller;
        this.price = price;
        this.date = date;
        this.position = position;
        items.put(auctionId, this);
    }


    public static boolean onDATE(auctionItem item){
        String date = item.getDate();
        String date1 = DateUtils.getGameDay();
        return DateUtils.getDaysBetween(date, date1) >= 3;
    }

    public static void onDownward(){
        List<auctionItem> items = getItems().values().stream().sorted(Comparator.comparingDouble(auctionItem::getPrice).reversed())
                .toList();
        items.getFirst();
    }
    public static void setPriceForItem(auctionItem item){
        ItemStack itemStack = item.getItem();
        ItemMeta meta = itemStack.getItemMeta();

    }
}
