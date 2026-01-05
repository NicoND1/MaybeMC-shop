package net.maybemc.shop.proxy.beta;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.shop.common.beta.BetaAccess;
import net.maybemc.shop.common.beta.GenerateBetaAccessParameter;
import net.maybemc.shop.proxy.ShopConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.codec.json.Jackson2JsonDecoder;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class BetaRepositoryRest implements BetaRepository {
    private final WebClient webClient;

    public BetaRepositoryRest() {
        ShopConfig config = Meybee.getInstance().getProvider(ShopConfig.class);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        this.webClient = WebClient.builder()
            .baseUrl(config.getRestEndpoint())
            .codecs(configurer -> {
                configurer.defaultCodecs().jackson2JsonEncoder(new Jackson2JsonEncoder(objectMapper));
                configurer.defaultCodecs().jackson2JsonDecoder(new Jackson2JsonDecoder(objectMapper));
            })
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }

    @Override
    public @NotNull CompletableFuture<List<BetaAccess>> generateAccesses(@NotNull GenerateBetaAccessParameter parameter) {
        return this.webClient.post()
            .uri("/beta/generate")
            .bodyValue(parameter)
            .retrieve()
            .bodyToFlux(BetaAccess.class)
            .collectList()
            .toFuture();
    }

    @Override
    public @NotNull CompletableFuture<BetaAccess> claimAccess(@NotNull String token, @NotNull UUID claimer) {
        return this.webClient.post()
            .uri("/beta/token/{token}/claim", token)
            .bodyValue(claimer)
            .retrieve()
            .bodyToMono(BetaAccess.class)
            .toFuture();
    }

    @Override
    public @NotNull CompletableFuture<Void> extendAccesses(@NotNull String cause, long newExpiry) {
        return this.webClient.post()
            .uri("/beta/cause/{cause}/extend", cause)
            .bodyValue(newExpiry)
            .retrieve()
            .bodyToMono(Void.class)
            .toFuture();
    }

    @Override
    public @NotNull CompletableFuture<Void> extendAccess(@NotNull String token, long newExpiry) {
        return this.webClient.post()
            .uri("/beta/token/{token}/extend", token)
            .bodyValue(newExpiry)
            .retrieve()
            .bodyToMono(Void.class)
            .toFuture();
    }

    @Override
    public @NotNull CompletableFuture<@Nullable BetaAccess> testAccess(@NotNull UUID player) {
        return this.webClient.get()
            .uri("/beta/test/{player}", player)
            .retrieve()
            .bodyToMono(BetaAccess.class)
            .toFuture();
    }
}
