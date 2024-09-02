package net.maybemc.shop.config;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.json.GsonCreator;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.catalog.ShopCatalog;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.GsonProduct;
import net.maybemc.shop.product.Product;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/shop-catalogs")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ShopCatalogsConfig implements GsonCreator {
    private List<ShopCatalog> catalogs;

    @Override
    public @NotNull Gson createGson(@NotNull GsonProvider gsonProvider) {
        ShopConfig shopConfig = Meybee.getInstance().getProvider(ShopConfig.class);
        return gsonProvider.createBuilder()
            .registerTypeAdapter(Product.class, new GsonProduct(shopConfig.getProductFactories()))
            .registerTypeAdapter(IconSupplier.class, new GsonIconSupplier())
            .create();
    }
}
