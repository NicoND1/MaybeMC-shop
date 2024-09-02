package net.maybemc.shop.product;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.Displayable;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.product.currency.CurrencyProduct;
import net.maybemc.shop.product.limit.ActiveLimitations;
import net.maybemc.shop.product.limit.Limitation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public abstract class Product implements Displayable {
    private final List<CurrencyProduct> possiblePrices;
    private boolean bundlePrices;
    private final Limitation limitation;

    public Product(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        this.possiblePrices = new ArrayList<>();
        this.bundlePrices = false;

        if (configuration.has("price")) {
            JsonElement priceObject = configuration.get("price");
            if (priceObject.isJsonArray()) {
                for (JsonElement element : priceObject.getAsJsonArray()) {
                    addPrice(element, deserializationContext);
                }
            } else {
                addPrice(priceObject, deserializationContext);
            }

            JsonElement bundlePricesElement = configuration.get("bundlePrices");
            if (bundlePricesElement != null) {
                this.bundlePrices = configuration.get("bundlePrices").getAsBoolean();
            }
        }

        if (configuration.has("limitation")) {
            JsonObject limitation = configuration.getAsJsonObject("limitation");
            this.limitation = new Limitation(limitation.get("key").getAsString(), limitation.get("cooldown").getAsLong(), TimeUnit.valueOf(limitation.get("cooldownUnit").getAsString()));
        } else {
            this.limitation = null;
        }
    }

    private void addPrice(JsonElement element, JsonDeserializationContext deserializationContext) {
        Product price = deserializationContext.deserialize(element, Product.class);
        if (price instanceof CurrencyProduct currencyProduct) {
            currencyProduct.setIsPrice();
            possiblePrices.add(currencyProduct);
        } else {
            ShopPlugin.LOGGER.warning("Product price isn't currency: " + price.getClass().getName());
        }
    }

    public List<CurrencyProduct> getPossiblePrices() { // TODO: support different prices (f.e. item stack from inventory)
        return possiblePrices;
    }

    public CompletableFuture<AffordResult> canAfford(User user, String currencyKey) {
        if (limitation != null) {
            return canAffordTestLimitation(user).thenCompose(affordResult -> {
                if (affordResult != null && affordResult.status() == AffordResultStatus.COOLDOWN) {
                    return CompletableFuture.completedFuture(affordResult);
                }
                return canAffordTestCurrency(user, currencyKey);
            });
        }
        return canAffordTestCurrency(user, currencyKey);
    }

    private CompletableFuture<AffordResult> canAffordTestLimitation(User user) {
        return user.getUserScope(ActiveLimitations.SCOPE_KEY).loadValue().thenApply(activeLimitations -> {
            if (activeLimitations.isLimited(limitation.key())) {
                return new AffordResult(AffordResultStatus.COOLDOWN, activeLimitations.getRemainingTime(limitation.key()), Collections.emptyList(), null);
            }
            return null;
        });
    }

    private CompletableFuture<AffordResult> canAffordTestCurrency(User user, String currencyKey) {
        if (possiblePrices.isEmpty()) {
            return CompletableFuture.completedFuture(AffordResult.NOT_SOLD);
        }

        if (bundlePrices()) {
            return Futures.join(possiblePrices.stream().map(price -> price.canAfford(user)).toList()).thenApply(affordResults -> {
                List<String> insufficientCurrencies = new ArrayList<>();
                for (AffordResult affordResult : affordResults) {
                    if (affordResult.insufficientCurrencies() != null && affordResult != AffordResult.SUCCESS) {
                        insufficientCurrencies.addAll(affordResult.insufficientCurrencies());
                    }
                }

                if (insufficientCurrencies.isEmpty()) {
                    return AffordResult.SUCCESS;
                }
                return new AffordResult(AffordResultStatus.CANT_AFFORD, -1, insufficientCurrencies, null);
            });
        } else {
            for (CurrencyProduct possiblePrice : possiblePrices) {
                if (possiblePrice.getCurrencyKey().equals(currencyKey)) {
                    return possiblePrice.canAfford(user);
                }
            }
        }
        return CompletableFuture.completedFuture(AffordResult.INVALID_CURRENCY);
    }

    public final CompletableFuture<GiveResult> giveTo(User user) {
        if (this instanceof Ownable ownable) {
            return ownable.hasOwned(user).thenCompose(aBoolean -> {
                if (aBoolean) {
                    if (this instanceof Compensatable compensatable) {
                        return compensatable.giveCompensationTo(user);
                    }
                    return CompletableFuture.completedFuture(alreadyOwnedResult());
                }
                return handleChildGiveTo(user, giveTo_(user));
            });
        }
        return handleChildGiveTo(user, giveTo_(user));
    }

    private CompletableFuture<GiveResult> handleChildGiveTo(User user, CompletableFuture<GiveResult> future) {
        return future.thenCompose(giveResult -> {
            if (giveResult.alreadyOwned()) {
                if (this instanceof Compensatable compensatable) {
                    return compensatable.giveCompensationTo(user);
                }
            }
            return CompletableFuture.completedFuture(giveResult);
        }).thenCompose(giveResult -> {
            if (limitation != null) {
                return user.getUserScope(ActiveLimitations.SCOPE_KEY).loadValue().thenCompose(activeLimitations -> {
                    activeLimitations.limit(limitation);
                    return user.getUserScope(ActiveLimitations.SCOPE_KEY).publish(PublisherType.DATABASE, activeLimitations).thenApply(unused -> giveResult);
                });
            }
            return CompletableFuture.completedFuture(giveResult);
        });
    }

    protected abstract CompletableFuture<GiveResult> giveTo_(User user);

    protected GiveResult successResult() {
        return GiveResult.SUCCESS;
    }

    protected GiveResult alreadyOwnedResult() {
        return GiveResult.ALREADY_OWNED;
    }

    protected GiveResult compensatedResult(Displayable compensation) {
        return new GiveResult(GiveResultStatus.COMPENSATED, null, compensation);
    }

    protected GiveResult errorResult() {
        return new GiveResult(GiveResultStatus.ERROR, null, null);
    }

    protected GiveResult errorResult(String context) {
        return new GiveResult(GiveResultStatus.ERROR, context, null);
    }

    protected GiveResult errorResult(User user, Throwable throwable, @Nullable String context) {
        ShopPlugin.LOGGER.log(
            Level.WARNING,
            String.format("Error giving product %s to %s (context: %s)", getClass().getName(), user.getUniqueId(), context),
            throwable
        );
        return errorResult(context);
    }

    public boolean bundlePrices() {
        return bundlePrices;
    }

    public static record GiveResult(GiveResultStatus status, @Nullable String errorContext,
                                    @Nullable Displayable compensation) {
        private static final GiveResult SUCCESS = new GiveResult(GiveResultStatus.SUCCESS, null, null);
        private static final GiveResult ALREADY_OWNED = new GiveResult(GiveResultStatus.ALREADY_OWNED, null, null);

        public boolean isSuccess() {
            return status == GiveResultStatus.SUCCESS;
        }

        public boolean alreadyOwned() {
            return status == GiveResultStatus.ALREADY_OWNED;
        }

        public boolean isCompensated() {
            return status == GiveResultStatus.COMPENSATED;
        }

        public boolean isError() {
            return status == GiveResultStatus.ERROR;
        }
    }

    public static enum GiveResultStatus {
        SUCCESS,
        ALREADY_OWNED,
        COMPENSATED,
        ERROR
    }

    public static record AffordResult(AffordResultStatus status, long remainingAmount,
                                      List<String> insufficientCurrencies, @Nullable String messageKey) {
        public static final AffordResult SUCCESS = new AffordResult(AffordResultStatus.SUCCESS, -1, Collections.emptyList(), null);
        public static final AffordResult NOT_SOLD = new AffordResult(AffordResultStatus.NOT_SOLD, -1, Collections.emptyList(), null);
        public static final AffordResult INVALID_CURRENCY = new AffordResult(AffordResultStatus.INVALID_CURRENCY, -1, Collections.emptyList(), null);

        public boolean canAfford() {
            return status == AffordResultStatus.SUCCESS;
        }
    }

    public static enum AffordResultStatus {
        SUCCESS,
        COOLDOWN,
        CANT_AFFORD,
        NOT_SOLD,
        INVALID_CURRENCY
    }

}
