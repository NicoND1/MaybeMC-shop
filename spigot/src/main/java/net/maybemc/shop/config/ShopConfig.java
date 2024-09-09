package net.maybemc.shop.config;

import com.google.gson.Gson;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.json.GsonCreator;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.icon.registry.IconRegistry;
import net.maybemc.shop.pass.PassNPCConfig;
import net.maybemc.shop.product.factory.ProductFactory;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/shop")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ShopConfig implements GsonCreator {
    private String languagePackName;
    private IconRegistry iconRegistry;
    private List<ProductFactory> productFactories;
    private boolean enableLottery = false;
    private boolean enableGreetings = false;
    private boolean enableHeadhunt = false;
    private String passApiEndpoint;
    private PassNPCConfig passNPC;

    @Override
    public @NotNull Gson createGson(@NotNull GsonProvider gsonProvider) {
        return gsonProvider.createBuilder()
            .registerTypeAdapter(ShopConfig.class, new GsonShopConfig())
            .registerTypeAdapter(IconSupplier.class, new GsonIconSupplier())
            .create();
    }
}
