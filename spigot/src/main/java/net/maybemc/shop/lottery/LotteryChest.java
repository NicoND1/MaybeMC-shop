package net.maybemc.shop.lottery;

import lombok.Getter;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * @author Nico_ND1
 */
@Getter
public class LotteryChest {
    private final String id;
    private final ItemStack icon;
    private final int inventorySlot;
    private final List<LotteryItemInfo> items;
    private final String currencyKey;

    public LotteryChest(String id, ItemStack icon, int inventorySlot, List<LotteryItemInfo> items, String currencyKey) {
        this.id = id;
        this.icon = icon;
        this.inventorySlot = inventorySlot;
        this.items = items;
        this.currencyKey = currencyKey;
    }

    public String getCurrencyKey() {
        return currencyKey + id;
    }
}
