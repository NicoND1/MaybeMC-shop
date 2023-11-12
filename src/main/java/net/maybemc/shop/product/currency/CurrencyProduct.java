package net.maybemc.shop.product.currency;

import com.google.common.base.MoreObjects;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.currency.Currency;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.icon.registry.RegistryIconSupplier;
import net.maybemc.shop.product.Product;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class CurrencyProduct extends Product {
    private final String key;
    private final int amount;

    private final IconSupplier iconSupplier;

    private boolean isPrice;

    public CurrencyProduct(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);
        JsonObject object = configuration.getAsJsonObject("currency");
        this.key = object.get("key").getAsString();
        if (object.has("amount")) {
            this.amount = object.get("amount").getAsInt();
        } else {
            this.amount = 1;
        }

        this.iconSupplier = new RegistryIconSupplier("currency-" + key);
    }

    public void setIsPrice() {
        isPrice = true;
    }

    public CompletableFuture<AffordResult> canAfford(User user) {
        return user.getUserScope(User.WALLET_KEY).loadValue().thenApply(userWallet -> {
            Currency currency = userWallet.getCurrency(key);
            if (currency.hasEnough(amount)) {
                return AffordResult.SUCCESS;
            } else {
                int remainingAmount = amount - currency.getValue();
                return new AffordResult(AffordResultStatus.CANT_AFFORD, remainingAmount, "product-currency-" + key + "-name");
            }
        });
    }

    @Override
    public IconSupplier iconSupplier() {
        if (isPrice) {
            return iconSupplier;
        } else {
            return user -> {
                ItemStack itemStack = iconSupplier.supplyIcon(user).clone();
                itemStack.setAmount(amount);
                return itemStack;
            };
        }
    }

    @Override
    public String translateName(User viewer) {
        if (isPrice) {
            return getLanguagePack().translate(viewer, "product-price", translateName_(viewer));
        } else {
            return translateName_(viewer);
        }
    }

    private String translateName_(User viewer) {
        return getLanguagePack().translate(
            viewer,
            String.format("product-currency-%s-name", key),
            amount
        );
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        if (isPrice) {
            return getLanguagePack().translate(
                viewer,
                String.format("product-currency-%s-price-lore", key),
                amount
            ).split("\n");
        } else {
            return getLanguagePack().translate(
                viewer,
                String.format("product-currency-%s-lore", key),
                amount
            ).split("\n");
        }
    }

    @Override
    protected CompletableFuture<GiveResult> giveTo_(User user) {
        return user.getUserScope(User.WALLET_KEY).publish(PublisherType.ALL, Wallet.createUpdate(key, isPrice ? -amount : amount)).thenApply(unused -> {
            return successResult();
        }).exceptionally(throwable -> {
            return errorResult(user, throwable, "key=" + key);
        });
    }

    public String getCurrencyKey() {
        return key;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("key", key)
            .add("amount", amount)
            .toString();
    }
}
