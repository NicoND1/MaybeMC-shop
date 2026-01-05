package net.maybemc.shop.proxy;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.i18n.LanguageRepository;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.proxy.beta.BetaListener;
import net.maybemc.shop.proxy.beta.BetaRepository;
import net.maybemc.shop.proxy.beta.BetaRepositoryRest;
import net.maybemc.shop.proxy.beta.command.BetaCommand;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * @author Nico_ND1
 */
@Plugin(
    id = "shop",
    name = "shop proxy",
    version = "${project.version}",
    dependencies = {
        @Dependency(id = "meybee")
    }
)
public class ShopProxyPlugin {
    private final ProxyServer proxyServer;

    @Inject
    public ShopProxyPlugin(ProxyServer proxyServer) {
        this.proxyServer = proxyServer;
    }

    @Subscribe(priority = -500)
    public void onInitialize(ProxyInitializeEvent event) {
        LanguagePack languagePack = Meybee.getInstance().getProvider(LanguageRepository.class).loadPacksRecursively("cosmetics", "shop");

        try {
            Meybee.getInstance().getProvider(GsonProvider.class).preLoadConfig(ShopConfig.class);
        } catch (IOException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException("Error loading config", e);
        }

        Meybee.getInstance().registerProvider(BetaRepository.class, new BetaRepositoryRest());

        ShopConfig config = Meybee.getInstance().getProvider(ShopConfig.class);
        if (config.isBetaLogin()) {
            enableBeta(languagePack);
        }
    }

    private void enableBeta(@NotNull LanguagePack languagePack) {
        CommandManager commandManager = this.proxyServer.getCommandManager();
        new BetaCommand(languagePack).register(commandManager);
        this.proxyServer.getEventManager().register(this, new BetaListener(this.proxyServer, this, languagePack));
    }
}
