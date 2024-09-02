package net.maybemc.shop.lottery.item.bundle;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.lucko.helper.item.ItemStackBuilder;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.shop.lottery.item.list.LotteryItemList;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Nico_ND1
 */
public class LotteryItemBundle implements LotteryItem {
    private final double probability;
    private final CosmeticRarity rarity;
    private final ItemStack icon;
    private final WinAnimation winAnimation;

    private final String key;
    private final List<LotteryItemInfo> subItems;

    public LotteryItemBundle(JsonObject configuration, JsonDeserializationContext context) {
        this.probability = configuration.get("probability").getAsDouble();
        this.rarity = CosmeticRarity.valueOf(configuration.get("rarity").getAsString());
        if (configuration.has("icon")) {
            this.icon = context.deserialize(configuration.get("icon"), ItemStack.class);
        } else {
            this.icon = new ItemStack(Material.valueOf(configuration.get("iconType").getAsString()));
        }
        if (configuration.has("winAnimation")) {
            this.winAnimation = WinAnimation.valueOf(configuration.get("winAnimation").getAsString());
        } else {
            this.winAnimation = WinAnimation.NONE;
        }

        this.key = configuration.get("key").getAsString();
        this.subItems = new ArrayList<>();
        for (JsonElement subItemElement : configuration.getAsJsonArray("subItems")) {
            this.subItems.add(context.deserialize(subItemElement, LotteryItemInfo.class));
        }
    }

    @Override
    public CompletableFuture<GiveResult> give(User target) {
        CompletableFuture<GiveResult> future = new CompletableFuture<>();
        AtomicInteger operationsDone = new AtomicInteger();
        for (LotteryItemInfo subItem : subItems) {
            LotteryItem lotteryItem;
            if (subItem instanceof LotteryItem lotteryItem1) {
                lotteryItem = lotteryItem1;
            } else if (subItem instanceof LotteryItemList lotteryItemList) {
                lotteryItem = lotteryItemList.getRandomItem();
            } else {
                throw new IllegalStateException("Lottery item type unknown: " + subItem.getClass().getName());
            }

            Futures.addCallback(lotteryItem.give(target), new FutureCallback<>() {
                @Override
                public void onSuccess(GiveResult giveResult) {
                    if (operationsDone.incrementAndGet() == subItems.size()) {
                        future.complete(giveResult);
                    }
                }

                @Override
                public void onFailure(@NotNull Throwable throwable) {
                    FutureCallback.super.onFailure(throwable);
                    if (operationsDone.incrementAndGet() == subItems.size()) {
                        future.complete(GiveResult.ERROR);
                    }
                }
            });
        }
        return future;
    }

    @Override
    public double getProbability() {
        return probability;
    }

    @Override
    public CosmeticRarity getRarity() {
        return rarity;
    }

    @Override
    public ItemStack getIcon(User target) {
        return icon;
    }

    @Override
    public ItemStack buildIcon(User target) {
        ItemStackBuilder itemStackBuilder = ItemStackBuilder.of(getIcon(target));
        String[] lore = translateLore(target.getUniqueId());
        String[] newLore = new String[lore.length];
        System.arraycopy(lore, 0, newLore, 0, lore.length);
        return itemStackBuilder
            .name(translateName(target.getUniqueId()))
            .lore(newLore)
            .flag(ItemFlag.values())
            .build();
    }

    @Override
    public String translateName(UUID target) {
        return getLanguagePack().translate(target, "lottery-win-bundle-" + key);
    }

    @Override
    public String[] translateLore(UUID target) {
        String[] lore = new String[subItems.size()];
        int i = 0;
        for (LotteryItemInfo subItem : subItems) {
            lore[i++] = getLanguagePack().translate(target, "lottery-win-bundle-entry", subItem.translateName(target));
        }
        return lore;
    }

    public void sendWinMessage(Player player) {
        player.sendMessage(getLanguagePack().translate(player.getUniqueId(), "lottery-spin-won-bundle", translateName(player.getUniqueId())));
        for (LotteryItemInfo subItem : subItems) {
            player.sendMessage(getLanguagePack().translate(player.getUniqueId(), "lottery-win-bundle-entry", subItem.translateName(player.getUniqueId())));
        }
    }

    private LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return null;
    }
}
