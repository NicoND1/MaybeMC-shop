package net.maybemc.shop.proxy.beta;

import net.maybemc.shop.common.beta.BetaAccess;
import net.maybemc.shop.common.beta.GenerateBetaAccessParameter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public interface BetaRepository {
    @NotNull CompletableFuture<List<BetaAccess>> generateAccesses(@NotNull GenerateBetaAccessParameter parameter);

    @NotNull CompletableFuture<BetaAccess> claimAccess(@NotNull String token, @NotNull UUID claimer);

    @NotNull CompletableFuture<Void> extendAccesses(@NotNull String cause, long newExpiry);

    @NotNull CompletableFuture<Void> extendAccess(@NotNull String token, long newExpiry);

    @NotNull CompletableFuture<@Nullable BetaAccess> testAccess(@NotNull UUID player);
}
