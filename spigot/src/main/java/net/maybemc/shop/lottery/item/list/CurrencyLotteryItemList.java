package net.maybemc.shop.lottery.item.list;

import com.google.common.base.Objects;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.lottery.item.CurrencyLotteryItem;
import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
public class CurrencyLotteryItemList implements LotteryItemList {
    private final CosmeticRarity rarity;
    private final double probability;
    private final ItemStack icon;
    private final WinAnimation winAnimation;

    private final String currencyKey;
    private final int minAmount;
    private final int maxAmount;

    public CurrencyLotteryItemList(JsonObject jsonObject, JsonDeserializationContext context) {
        this.rarity = CosmeticRarity.valueOf(jsonObject.get("rarity").getAsString());
        this.probability = jsonObject.get("probability").getAsDouble();
        if (jsonObject.has("icon")) {
            this.icon = context.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else {
            this.icon = new ItemStack(Material.valueOf(jsonObject.get("iconType").getAsString()));
        }
        if (jsonObject.has("winAnimation")) {
            this.winAnimation = LotteryItem.WinAnimation.valueOf(jsonObject.get("winAnimation").getAsString());
        } else {
            this.winAnimation = LotteryItem.WinAnimation.NONE;
        }

        this.currencyKey = jsonObject.get("currencyKey").getAsString();
        this.minAmount = jsonObject.getAsJsonObject("amount").get("min").getAsInt();
        this.maxAmount = jsonObject.getAsJsonObject("amount").get("max").getAsInt();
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
        return getLanguagePack().translate(target, String.format("lottery-item-list-currency-%s-%d_%d-name", currencyKey, minAmount, maxAmount));
    }

    @Override
    public String[] translateLore(UUID target) {
        return getLanguagePack().translate(target, String.format("lottery-item-list-currency-%s-%d_%d-lore", currencyKey, minAmount, maxAmount)).split("\n");
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return null;
    }

    @Override
    public LotteryItem getRandomItem() {
        int amount = RandomUtils.nextInt(minAmount, maxAmount + 1);
        return new CurrencyLotteryItem(probability, rarity, icon, winAnimation, currencyKey, amount);
    }

    private LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CurrencyLotteryItemList that = (CurrencyLotteryItemList) o;
        return minAmount == that.minAmount && maxAmount == that.maxAmount && Objects.equal(currencyKey, that.currencyKey);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(currencyKey, minAmount, maxAmount);
    }
}
