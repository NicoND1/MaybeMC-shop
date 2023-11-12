package net.maybemc.shop.lottery.item;

import com.google.common.base.Objects;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public class CurrencyLotteryItem implements LotteryItem {
    private final double probability;
    private final CosmeticRarity rarity;
    private final ItemStack icon;
    private final WinAnimation winAnimation;

    private final String currencyKey;
    private final int currencyAmount;

    public CurrencyLotteryItem(double probability, CosmeticRarity rarity, ItemStack icon, WinAnimation winAnimation, String currencyKey, int currencyAmount) {
        this.probability = probability;
        this.rarity = rarity;
        this.icon = icon;
        this.winAnimation = winAnimation;
        this.currencyKey = currencyKey;
        this.currencyAmount = currencyAmount;
    }

    public CurrencyLotteryItem(JsonObject jsonObject, JsonDeserializationContext context) {
        this.probability = jsonObject.get("probability").getAsDouble();
        this.rarity = CosmeticRarity.valueOf(jsonObject.get("rarity").getAsString());
        if (jsonObject.has("icon")) {
            this.icon = context.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else {
            this.icon = new ItemStack(Material.valueOf(jsonObject.get("iconType").getAsString()));
        }
        if (jsonObject.has("winAnimation")) {
            this.winAnimation = WinAnimation.valueOf(jsonObject.get("winAnimation").getAsString());
        } else {
            this.winAnimation = WinAnimation.NONE;
        }
        this.currencyKey = jsonObject.get("currencyKey").getAsString();
        this.currencyAmount = jsonObject.get("currencyAmount").getAsInt();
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
    public String translateName(UUID target) {
        return getLanguagePack().translate(target, "lottery-win-currency-name", getLanguagePack().translate(target, "currency-" + currencyKey, currencyAmount));
    }

    @Override
    public String[] translateLore(UUID target) {
        return getLanguagePack().translate(target, "lottery-win-currency-lore", getLanguagePack().translate(target, "currency-" + currencyKey, currencyAmount)).split("\n");
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public CompletableFuture<GiveResult> give(User target) {
        return target.getUserScope(User.WALLET_KEY).publish(PublisherType.DATABASE, Wallet.createUpdate(currencyKey, currencyAmount))
            .thenApply(unused -> GiveResult.SUCCESS)
            .exceptionally(throwable -> {
                Meybee.getLogger().log(Level.WARNING, "Error giving currency lottery item to " + target + ": " + currencyKey + "=" + currencyAmount, throwable);
                return GiveResult.ERROR;
            });
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return null;
    }

    private LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CurrencyLotteryItem that = (CurrencyLotteryItem) o;
        return currencyAmount == that.currencyAmount && Objects.equal(currencyKey, that.currencyKey);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(currencyKey, currencyAmount);
    }
}
