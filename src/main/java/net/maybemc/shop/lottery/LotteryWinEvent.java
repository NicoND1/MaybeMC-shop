package net.maybemc.shop.lottery;

import net.maybemc.shop.lottery.item.LotteryItem;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * @author Nico_ND1
 */
public class LotteryWinEvent extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final LotteryChest chest;
    private final LotteryItem lotteryItem;

    public LotteryWinEvent(LotteryChest chest, LotteryItem lotteryItem) {
        this.chest = chest;
        this.lotteryItem = lotteryItem;
    }

    public LotteryChest getChest() {
        return chest;
    }

    public LotteryItem getLotteryItem() {
        return lotteryItem;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
