package net.maybemc.shop.lottery.item;

import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.lottery.item.list.LotteryItemList;
import net.maybemc.meybee.api.user.User;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public final class UnavailableLotteryItem implements LotteryItem {
    private final LotteryItemList itemList;

    public UnavailableLotteryItem(LotteryItemList itemList) {
        this.itemList = itemList;
    }

    @Override
    public CompletableFuture<GiveResult> give(User target) {
        return CompletableFuture.completedFuture(GiveResult.ERROR);
    }

    @Override
    public double getProbability() {
        return itemList.getProbability();
    }

    @Override
    public CosmeticRarity getRarity() {
        return itemList.getRarity();
    }

    @Override
    public ItemStack getIcon(User target) {
        return itemList.getIcon(target);
    }

    @Override
    public String translateName(UUID target) {
        return itemList.translateName(target);
    }

    @Override
    public String[] translateLore(UUID target) {
        return itemList.translateLore(target);
    }

    @Override
    public WinAnimation getWinAnimation() {
        return itemList.getWinAnimation();
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return itemList.getConsolationPrice();
    }
}
