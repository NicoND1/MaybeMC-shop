package net.maybemc.shop.pass;

import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.meybee.api.protocol.PacketRegistry;
import net.maybemc.meybee.api.protocol.client.PacketClient;
import net.maybemc.meybee.api.protocol.server.PacketServerConnection;
import net.maybemc.meybee.api.user.scope.UserScopeKey;
import net.maybemc.meybee.api.user.scope.currency.CurrencyPublishDelegator;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.common.ShopPacketRegister;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassProgress;
import net.maybemc.shop.common.pass.PassReward;
import net.maybemc.shop.common.pass.protocol.PassExpirePacket;
import net.maybemc.shop.common.pass.protocol.PassReloadPacket;
import net.maybemc.shop.config.ShopConfig;
import net.maybemc.shop.pass.event.PassExpireEvent;
import net.maybemc.shop.pass.event.PassLoadEvent;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public final class PassRepositoryRest implements PassRepository {
    private final ShopConfig config;
    private final RestTemplate restTemplate;
    private Pass currentPass;

    private final UserScopeKey<PassProgress> progressScopeKey;

    public PassRepositoryRest(LanguagePack languagePack) {
        this.config = Meybee.getInstance().getProvider(ShopConfig.class);

        this.restTemplate = new RestTemplate();

        GsonProvider gsonProvider = Meybee.getInstance().getProvider(GsonProvider.class);
        this.restTemplate.setMessageConverters(List.of(
            new GsonHttpMessageConverter(gsonProvider.createGson())
        ));

        PacketClient packetClient = Meybee.getInstance().getProvider(PacketClient.class, PacketRegistry.DEFAULT_NAME);
        PacketRegistry packetRegistry = packetClient.getPacketRegistry();
        ShopPacketRegister.registerPackets(packetRegistry);

        packetRegistry.registerListener(PassExpirePacket.class, this::handlePassExpire, 0);
        packetRegistry.registerListener(PassReloadPacket.class, this::handlePassReload, 0);

        loadCurrentPass();

        this.progressScopeKey = UserScopeKey.createKey("shop-pass-progress", PassProgress.class, new PassProgressPublisherRest(this.restTemplate)).disableOfflineCache();

        Bukkit.getPluginManager().registerEvents(new PassListener(this), JavaPlugin.getPlugin(ShopPlugin.class));

        Meybee.getInstance().registerProvider(CurrencyPublishDelegator.class, new PassCurrencyPublishDelegator("shop-pass-experience", this));

        PassNPCConfig passNPCConfig = this.config.getPassNPC();
        if (passNPCConfig != null) {
            PassNPC passNPC = new PassNPC(languagePack, passNPCConfig.getSkin(), passNPCConfig.getWarp());
            passNPC.spawn();
        }
    }

    private void handlePassExpire(PacketServerConnection connection, PassExpirePacket packet) {
        if (this.currentPass != null && this.currentPass.getId().equals(packet.getId())) {
            expireCurrentPass();
        } else {
            ShopPlugin.LOGGER.warning("Received PassExpirePacket for unknown pass: " + packet.getId());
        }
    }

    private void expireCurrentPass() {
        if (this.currentPass != null) {
            Pass currentPass = this.currentPass;
            ShopPlugin.LOGGER.info("Expiring current pass: " + currentPass.getId());

            this.currentPass = null;

            HelperExecutors.sync().execute(() -> {
                Bukkit.getPluginManager().callEvent(new PassExpireEvent(currentPass));
            });
        }
    }

    private void handlePassReload(PacketServerConnection connection, PassReloadPacket packet) {
        loadCurrentPass();
    }

    private void loadCurrentPass() {
        ShopPlugin.LOGGER.info("Loading current pass...");

        Futures.addCallback(CompletableFuture.supplyAsync(() -> {
            String url = this.config.getPassApiEndpoint() + "/api/v1/pass/current";
            ResponseEntity<Pass> passResponse = this.restTemplate.getForEntity(url, Pass.class);
            if (passResponse.getStatusCode() != HttpStatus.OK) {
                ShopPlugin.LOGGER.warning("No current pass found, because server returned status code: " + passResponse.getStatusCode());
                return null;
            }

            Pass pass = passResponse.getBody();
            if (pass == null) {
                return null;
            }

            if (this.currentPass != null && Objects.equals(this.currentPass.getId(), pass.getId())) {
                return null;
            }

            expireCurrentPass();

            this.currentPass = pass;
            ShopPlugin.LOGGER.info("Current pass loaded: " + pass.getId());

            return pass;
        }), new FutureCallback<>() {
            @Override
            public void onSuccess(Pass pass) {
                if (pass == null) {
                    ShopPlugin.LOGGER.warning("No current pass loaded.");
                } else {
                    ShopPlugin.LOGGER.info("Current pass loaded: " + pass.getId());
                    Bukkit.getPluginManager().callEvent(new PassLoadEvent(pass));
                }
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                ShopPlugin.LOGGER.log(Level.SEVERE, "Failed to load current pass", throwable);
                // TODO: retry
            }
        }, HelperExecutors.sync());
    }

    @Override
    public @NotNull Optional<Pass> getCurrentPass() {
        return Optional.ofNullable(this.currentPass);
    }

    @Override
    public @NotNull CompletableFuture<Void> collectReward(@NotNull Pass pass, @NotNull UUID player, @NotNull PassReward reward) {
        return CompletableFuture.supplyAsync(() -> {
            String url = this.config.getPassApiEndpoint() + "/api/v1/pass/find/" + pass.getId() + "/progress/" + player + "/reward/collect";
            this.restTemplate.postForEntity(url, reward.getId(), Void.class);
            return null;
        });
    }

    @Override
    public @NotNull UserScopeKey<PassProgress> progressScopeKey() {
        return this.progressScopeKey;
    }
}
