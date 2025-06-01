package net.maybemc.shop.proxy.beta;

import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.AdventureLanguagePack;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.shop.common.beta.BetaAccess;
import net.maybemc.shop.proxy.ShopConfig;
import net.maybemc.shop.proxy.ShopProxyPlugin;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public class BetaListener {
    private final ProxyServer server;
    private final ShopProxyPlugin plugin;
    private final ShopConfig config;
    private final BetaRepository betaRepository;
    private final AdventureLanguagePack languagePack;

    public BetaListener(ProxyServer server, ShopProxyPlugin plugin, LanguagePack languagePack) {
        this.server = server;
        this.plugin = plugin;
        this.config = Meybee.getInstance().getProvider(ShopConfig.class);
        this.betaRepository = Meybee.getInstance().getProvider(BetaRepository.class);
        this.languagePack = languagePack.adventure();
    }

    @Subscribe(priority = 1)
    public void onLogin(LoginEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("beta.bypass")) {
            return;
        }

        try {
            BetaAccess betaAccess = this.betaRepository.testAccess(player.getUniqueId()).get(5L, TimeUnit.SECONDS);
            if (betaAccess == null || betaAccess.isExpired()) {
                disallowBetaLogin(event);
            } else {
                sendAllowance(player, betaAccess);
            }
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            Meybee.getLogger().log(Level.WARNING, "Error testing beta access for " + player, e);
            disallowBetaLogin(event);
        }
    }

    private void sendAllowance(Player player, BetaAccess betaAccess) {
        server.getScheduler().buildTask(this.plugin, () -> {
            if (!player.isActive()) {
                return;
            }

            String duration = this.config.getBetaLoginDurationTranslator().translate(player.getUniqueId(), betaAccess.getTimeLeft());

            Locale locale = getLocale(player.getUniqueId());
            Component translate = this.languagePack.translate(locale, "beta-login-allowed", duration, betaAccess.getCause());
            player.sendMessage(translate);
        }).delay(1L, TimeUnit.SECONDS).schedule();
    }

    private void disallowBetaLogin(LoginEvent event) {
        Player player = event.getPlayer();

        Component translate = this.languagePack.translate(getLocale(player.getUniqueId()), "beta-login-denied");
        event.setResult(ResultedEvent.ComponentResult.denied(translate));
    }

    protected Locale getLocale(UUID uuid) {
        net.maybemc.meybee.api.user.UserRepository userRepository = Meybee.getInstance().getProvider(net.maybemc.meybee.api.user.UserRepository.class);
        User user = userRepository.getOfflineUser(uuid);
        UserScope<Locale> languageScope = user.getUserScope(User.LANGUAGE_KEY);

        try {
            return languageScope.loadValue().get(2L, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            return Locale.getDefault();
        }
    }
}
