package net.maybemc.shop.product;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.icon.IconSupplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class ProductBundle extends Product {
    private final String key;
    private final List<Product> subProducts;

    private final IconSupplier iconSupplier;

    public ProductBundle(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);
        this.subProducts = new ArrayList<>();
        for (JsonElement subProductElement : configuration.getAsJsonArray("subProducts")) {
            subProducts.add(deserializationContext.deserialize(subProductElement, Product.class));
        }

        this.key = configuration.get("key").getAsString();
        this.iconSupplier = deserializationContext.deserialize(configuration.get("iconSupplier"), IconSupplier.class);
    }

    @Override
    public IconSupplier iconSupplier() {
        return iconSupplier;
    }

    @Override
    public String translateName(User viewer) {
        return getLanguagePack().translate(viewer, "product-bundle-" + key + "-name");
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        return getLanguagePack().translate(viewer, "product-bundle-" + key + "-lore").split("\n");
    }

    @Override
    protected CompletableFuture<GiveResult> giveTo_(User user) {
        CompletableFuture<GiveResult> future = new CompletableFuture<>();
        List<GiveResult> results = Collections.synchronizedList(new ArrayList<>());
        for (Product subProduct : subProducts) {
            Futures.addCallback(subProduct.giveTo(user), new FutureCallback<>() {
                @Override
                public void onSuccess(GiveResult giveResult) {
                    results.add(giveResult);
                    advance();
                }

                @Override
                public void onFailure(@NotNull Throwable throwable) {
                    FutureCallback.super.onFailure(throwable);

                    results.add(subProduct.errorResult());
                    advance();
                }

                private void advance() {
                    if (results.size() == subProducts.size()) {
                        for (GiveResult result : results) {
                            if (!result.isSuccess()) {
                                future.complete(result);
                                break;
                            }
                        }

                        future.complete(successResult());
                    }
                }
            });
        }
        return future;
    }
}
