package net.maybemc.shop.lottery.item;

import com.google.common.base.Objects;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
public class CurrencyConsolationPrice implements ConsolationPrice {
    private final String currencyKey;
    private final int currencyAmount;
    private final ItemStack icon;

    public CurrencyConsolationPrice(JsonObject jsonObject, JsonDeserializationContext context) {
        this.currencyKey = jsonObject.get("currencyKey").getAsString();
        this.currencyAmount = jsonObject.get("currencyAmount").getAsInt();
        if (jsonObject.has("icon")) {
            this.icon = context.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else {
            this.icon = new ItemStack(Material.valueOf(jsonObject.get("iconType").getAsString()));
        }
    }

    @Override
    public ItemStack getIcon() {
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
    public void giveTo(User user) {
        user.getUserScope(User.WALLET_KEY).publish(PublisherType.DATABASE, Wallet.createUpdate(currencyKey, currencyAmount));
    }

    private LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CurrencyConsolationPrice that = (CurrencyConsolationPrice) o;
        return currencyAmount == that.currencyAmount && Objects.equal(currencyKey, that.currencyKey);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(currencyKey, currencyAmount);
    }
}
