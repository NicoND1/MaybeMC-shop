package net.maybemc.shop.pass;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.Publisher;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassProgress;
import net.maybemc.shop.config.ShopConfig;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public final class PassProgressPublisherRest implements Publisher<PassProgress> {
    private final ShopConfig shopConfig;
    private final RestTemplate restTemplate;

    PassProgressPublisherRest(@NotNull RestTemplate restTemplate) {
        this.shopConfig = Meybee.getInstance().getProvider(ShopConfig.class);
        this.restTemplate = restTemplate;
    }

    @Override
    public @NotNull CompletableFuture<Void> publish(UserScope<PassProgress> userScope, PassProgress progress) {
        double experienceToAdd = progress.flush();

        return CompletableFuture.supplyAsync(() -> {
            String url = this.shopConfig.getPassApiEndpoint() + "/api/v1/pass/find/" + progress.getPassId() + "/progress/" + progress.getPlayer() + "/add";
            this.restTemplate.postForEntity(url, experienceToAdd, Void.class);
            return null;
        });
    }

    @Override
    public @NotNull CompletableFuture<PassProgress> load(@NotNull UserScope<PassProgress> userScope) {
        PassRepository passRepository = Meybee.getInstance().getProvider(PassRepository.class);
        Optional<Pass> currentPass = passRepository.getCurrentPass();
        if (currentPass.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }

        Pass pass = currentPass.get();
        return CompletableFuture.supplyAsync(() -> {
            String url = this.shopConfig.getPassApiEndpoint() + "/api/v1/pass/find/" + pass.getId() + "/progress/" + userScope.getUser().getUniqueId();
            return this.restTemplate.getForObject(url, PassProgress.class);
        });
    }

    @Override
    public @NotNull PublisherType getType() {
        return PublisherType.DATABASE;
    }
}
