package net.maybemc.shop.lottery.item;

import net.maybemc.meybee.api.user.User;

import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public interface LotteryItem extends LotteryItemInfo {
    CompletableFuture<GiveResult> give(User target);
}
