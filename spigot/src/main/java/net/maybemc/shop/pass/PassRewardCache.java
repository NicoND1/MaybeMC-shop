package net.maybemc.shop.pass;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.Gson;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.config.GsonIconSupplier;
import net.maybemc.shop.config.ShopConfig;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.GsonProduct;
import net.maybemc.shop.product.Product;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class PassRewardCache {
    private static final Cache<ProductData, Product> RESOLVED_CACHE;
    private static final Gson GSON;

    static {
        RESOLVED_CACHE = CacheBuilder.newBuilder()
            .expireAfterAccess(60L, TimeUnit.SECONDS)
            .build();

        ShopConfig shopConfig = Meybee.getInstance().getProvider(ShopConfig.class);
        GsonProvider gsonProvider = Meybee.getInstance().getProvider(GsonProvider.class);
        GSON = gsonProvider.createBuilder()
            .registerTypeAdapter(Product.class, new GsonProduct(shopConfig.getProductFactories()))
            .registerTypeAdapter(IconSupplier.class, new GsonIconSupplier())
            .create();
    }

    private PassRewardCache() {
    }

    public static @NotNull Product resolve(@NotNull ProductData data) {
        try {
            return RESOLVED_CACHE.get(data, () -> {
                if (data.jsonRaw() == null) {
                    throw new IllegalStateException("jsonRaw is null");
                }

                return GSON.fromJson(data.jsonRaw(), Product.class);
            });
        } catch (ExecutionException e) {
            throw new RuntimeException("Error resolving product for " + data, e);
        }
    }
}
