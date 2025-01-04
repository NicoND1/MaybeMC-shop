package net.maybemc.shop.product.currency;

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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class CurrencyProduct extends Product {
    private final String key;
    private final int amount;

    private final IconSupplier iconSupplier;

    private boolean isPrice;
    private Integer priceReductionFlat;
    private Double priceReductionPercentage;

    public CurrencyProduct(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);
        JsonObject object = configuration.getAsJsonObject("currency");
        if (object == null) {
            object = configuration;
        }

        this.key = object.get("key").getAsString();
        if (object.has("amount")) {
            this.amount = object.get("amount").getAsInt();
        } else {
            this.amount = 1;
        }

        if (object.has("priceReductionFlat")) {
            this.priceReductionFlat = object.get("priceReductionFlat").getAsInt();
        }
        if (object.has("priceReductionPercentage")) {
            this.priceReductionPercentage = object.get("priceReductionPercentage").getAsDouble();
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
                return new AffordResult(AffordResultStatus.CANT_AFFORD, remainingAmount, List.of(key), "product-currency-" + key + "-name");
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
            getPrice()
        );
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        if (isPrice) {
            return translatePriceLore(viewer).split("\n");
        } else {
            return getLanguagePack().translate(viewer, "product-currency-" + key + "-lore", amount).split("\n");
        }
    }

    public @NotNull String translateShortLore(User viewer, boolean affordable) {
        return translatePriceLore(viewer) + " " + getLanguagePack().translate(viewer, "product-price-" + (affordable ? "affordable" : "not-affordable"));
    }

    private String translatePriceLore(User viewer) {
        if (priceReductionFlat != null) {
            return getLanguagePack().translate(viewer, "product-currency-" + key + "-price-reduced-flat-lore", amount, getPrice(), priceReductionFlat);
        } else if (priceReductionPercentage != null) {
            return getLanguagePack().translate(viewer, "product-currency-" + key + "-price-reduced-percentage-lore", amount, getPrice(), priceReductionPercentage * 100.0D);
        }

        return getLanguagePack().translate(viewer, "product-currency-" + key + "-price-lore", amount);
    }

    @Override
    protected CompletableFuture<GiveResult> giveTo_(User user) {
        return user.getUserScope(User.WALLET_KEY).publish(PublisherType.ALL, Wallet.createUpdate(key, isPrice ? -getPrice() : amount)).thenApply(unused -> {
            return successResult();
        }).exceptionally(throwable -> {
            return errorResult(user, throwable, "key=" + key);
        });
    }

    private int getPrice() {
        if (priceReductionFlat != null) {
            return amount - priceReductionFlat;
        } else if (priceReductionPercentage != null) {
            return (int) (amount * (1 - priceReductionPercentage));
        } else {
            return amount;
        }
    }

    public String getCurrencyKey() {
        return key;
    }

    public int getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        if (priceReductionFlat != null) {
            return "Currency (" + key + ", " + (isPrice ? -amount : amount) + ", " + priceReductionFlat + ")";
        } else if (priceReductionPercentage != null) {
            return "Currency (" + key + ", " + (isPrice ? -amount : amount) + ", " + priceReductionPercentage + ")";
        }
        return "Currency (" + key + ", " + (isPrice ? -amount : amount) + ")";
    }
}
