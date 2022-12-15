package net.maybemc.shop;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.i18n.LanguageRepository;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.catalog.ShopCatalog;
import net.maybemc.shop.catalog.ShopCatalogCommand;
import net.maybemc.shop.catalog.ShopCatalogVillager;
import net.maybemc.shop.config.GsonIconSupplier;
import net.maybemc.shop.config.ShopCatalogsConfig;
import net.maybemc.shop.config.ShopConfig;
import net.maybemc.shop.gui.CatalogCategoryGuiUpdateTask;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.GsonProduct;
import net.maybemc.shop.product.Product;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * @author Nico_ND1
 */
// TODO: the plan for this plugin is to use it everywhere where we use products (f.e. lottery)
public class ShopPlugin extends JavaPlugin {
    public static final Logger LOGGER = Meybee.prefixedLogger("shop");

    private LanguagePack languagePack;

    @Override
    public void onEnable() {
        GsonProvider gsonProvider = Meybee.getInstance().getProvider(GsonProvider.class);
        try {
            ShopConfig shopConfig = gsonProvider.preLoadAndGetConfig(ShopConfig.class);
            Meybee.getInstance().registerProvider(shopConfig.getIconRegistry());
            languagePack = Meybee.getInstance().getProvider(LanguageRepository.class).loadPack(shopConfig.getLanguagePackName());
            gsonProvider.registerConsumer(gsonBuilder -> {
                gsonBuilder
                    .registerTypeAdapter(Product.class, new GsonProduct(shopConfig.getProductFactories()))
                    .registerTypeAdapter(IconSupplier.class, new GsonIconSupplier());
            });

            ShopCatalogsConfig catalogsConfig = Meybee.getInstance().getProvider(GsonProvider.class).preLoadAndGetConfig(ShopCatalogsConfig.class);
            for (ShopCatalog catalog : catalogsConfig.getCatalogs()) {
                if (catalog.getVillagerSpawn() != null) {
                    ShopCatalogVillager villager = new ShopCatalogVillager(languagePack, catalog);
                    getServer().getPluginManager().registerEvents(villager, this);
                }
            }

            getCommand("shopcatalog").setExecutor(new ShopCatalogCommand(getLanguagePack(), catalogsConfig));
        } catch (IOException | InstantiationException | IllegalAccessException exception) {
            throw new RuntimeException(exception);
        }

        getServer().getScheduler().runTaskTimer(this, new CatalogCategoryGuiUpdateTask(), 3 * 20, 3 * 20);
    }

    public LanguagePack getLanguagePack() {
        return languagePack;
    }
}

/*
Config:
{
    "languagePackName": "",
    "iconRegistry": {
        "currency-coins": {
            "item": "GOLD_INGOT"
        },
        ...
    },
    "productFactories": [
        {
            "factoryClass": "net.maybemc.shop.product.factory.ReflectionProductFactory",
            "type": "currency",
            "class": "net.maybemc.shop.product.currency.CurrencyProduct"
        },
        ...
    ]
}
 */
