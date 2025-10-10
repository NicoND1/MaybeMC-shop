package net.maybemc.shop;

import me.lucko.helper.Schedulers;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.i18n.LanguageRepository;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.meybee.api.protocol.PacketRegistry;
import net.maybemc.meybee.api.protocol.client.PacketClient;
import net.maybemc.shop.catalog.ShopCatalog;
import net.maybemc.shop.catalog.ShopCatalogCommand;
import net.maybemc.shop.catalog.ShopCatalogNPC;
import net.maybemc.shop.config.ShopCatalogsConfig;
import net.maybemc.shop.config.ShopConfig;
import net.maybemc.shop.greeting.GreetingConfig;
import net.maybemc.shop.greeting.GreetingListener;
import net.maybemc.shop.gui.CatalogCategoryGuiUpdateTask;
import net.maybemc.shop.headhunt.HeadhuntCommand;
import net.maybemc.shop.headhunt.HeadhuntConfig;
import net.maybemc.shop.headhunt.HeadhuntGlobalConfig;
import net.maybemc.shop.headhunt.HeadhuntListener;
import net.maybemc.shop.headhunt.HeadhuntService;
import net.maybemc.shop.lottery.LotteryWinListener;
import net.maybemc.shop.lottery.config.LotteryCommand;
import net.maybemc.shop.lottery.config.LotteryConfig;
import net.maybemc.shop.lottery.gui.OpenLotteryCommand;
import net.maybemc.shop.lottery.spawnchest.LotterySpawnChest;
import net.maybemc.shop.pass.PassCommand;
import net.maybemc.shop.pass.PassRepository;
import net.maybemc.shop.pass.PassRepositoryRest;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author Nico_ND1
 */
public class ShopPlugin extends JavaPlugin {
    public static final Logger LOGGER = Meybee.prefixedLogger("shop");

    private LanguagePack languagePack;

    @Override
    public void onEnable() {
        GsonProvider gsonProvider = Meybee.getInstance().getProvider(GsonProvider.class);
        try {
            ShopConfig shopConfig = gsonProvider.preLoadAndGetConfig(ShopConfig.class);
            Meybee.getInstance().registerProvider(shopConfig.getIconRegistry());
            languagePack = Meybee.getInstance().getProvider(LanguageRepository.class).loadPacksRecursively(shopConfig.getLanguagePackName(), "cities", "cosmetics"); // TODO

            ShopCatalogsConfig catalogsConfig = Meybee.getInstance().getProvider(GsonProvider.class).preLoadAndGetConfig(ShopCatalogsConfig.class);
            for (ShopCatalog catalog : catalogsConfig.getCatalogs()) {
                if (catalog.getNpcConfiguration() != null) {
                    ShopCatalogNPC npc = new ShopCatalogNPC(languagePack, catalog);

                    // race condition, but who cares.. right?
                    Schedulers.sync().runLater(npc::spawn, 10L, TimeUnit.SECONDS);
                }
            }

            if (shopConfig.isEnableLottery()) {
                enableLottery();
            }

            getCommand("shopcatalog").setExecutor(new ShopCatalogCommand(getLanguagePack(), catalogsConfig));

            if (shopConfig.isEnableGreetings()) {
                enableGreetings();
            }
            if (shopConfig.isEnableHeadhunt()) {
                enableHeadhunt();
            }

            Meybee.getInstance().registerProvider(PassRepository.class, new PassRepositoryRest(languagePack));
            getCommand("pass").setExecutor(new PassCommand(languagePack));
        } catch (IOException | InstantiationException | IllegalAccessException exception) {
            throw new RuntimeException(exception);
        }

        PacketClient packetClient = Meybee.getInstance().getProvider(PacketClient.class, PacketRegistry.DEFAULT_NAME);
        packetClient.addGroup("shop");

        getServer().getScheduler().runTaskTimer(this, new CatalogCategoryGuiUpdateTask(), 3 * 20, 3 * 20);

        for (World world : Bukkit.getWorlds()) {
            world.setTime(16000L);
        }
    }

    public void enableLottery() {
        try {
            LotteryConfig config = Meybee.getInstance().getProvider(GsonProvider.class).preLoadAndGetConfig(LotteryConfig.class);
            enableLottery(config);
        } catch (IOException | InstantiationException | IllegalAccessException exception) {
            exception.printStackTrace();
        }
    }

    public void enableLottery(LotteryConfig config) {
        new LotterySpawnChest(config, languagePack);

        getCommand("openlottery").setExecutor(new OpenLotteryCommand(languagePack, config));
        getCommand("lottery").setExecutor(new LotteryCommand(config, languagePack));
        getServer().getPluginManager().registerEvents(new LotteryWinListener(config, languagePack), this);
    }

    public LanguagePack getLanguagePack() {
        return languagePack;
    }

    public void setLanguagePack(LanguagePack languagePack) {
        this.languagePack = languagePack;
    }

    private void enableGreetings() {
        try {
            GreetingConfig config = Meybee.getInstance().getProvider(GsonProvider.class).preLoadAndGetConfig(GreetingConfig.class);
            Bukkit.getPluginManager().registerEvents(new GreetingListener(config, languagePack), this);
        } catch (IOException | InstantiationException | IllegalAccessException exception) {
            exception.printStackTrace();
        }
    }

    private void enableHeadhunt() {
        GsonProvider gsonProvider = Meybee.getInstance().getProvider(GsonProvider.class);
        try {
            HeadhuntConfig config = gsonProvider.preLoadAndGetConfig(HeadhuntConfig.class);
            HeadhuntGlobalConfig globalConfig = gsonProvider.preLoadAndGetConfig(HeadhuntGlobalConfig.class);

            HeadhuntService service = new HeadhuntService(languagePack, globalConfig, config);
            Meybee.getInstance().registerProvider(service);

            Bukkit.getPluginManager().registerEvents(new HeadhuntListener(service), this);

            getCommand("headhunt").setExecutor(new HeadhuntCommand());
        } catch (IOException | InstantiationException | IllegalAccessException e) {
            Meybee.getLogger().log(Level.WARNING, "Failed to load headhunt config", e);
        }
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
