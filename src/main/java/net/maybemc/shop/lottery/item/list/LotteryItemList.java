package net.maybemc.shop.lottery.item.list;

import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.shop.lottery.item.LotteryItemInfo;

/**
 * @author Nico_ND1
 */
public interface LotteryItemList extends LotteryItemInfo {
    LotteryItem getRandomItem();
}
