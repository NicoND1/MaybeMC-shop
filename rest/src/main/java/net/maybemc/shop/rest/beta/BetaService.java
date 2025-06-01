package net.maybemc.shop.rest.beta;

import net.maybemc.shop.common.beta.BetaAccess;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * @author Nico_ND1
 */
public interface BetaService {
    @NotNull List<BetaAccess> generateAccesses(@NotNull String cause, @NotNull UUID issuer, long expiry, int amount);

    @Nullable BetaAccess claimAccess(@NotNull String token, @NotNull UUID claimer);

    void extendAccesses(@NotNull String cause, long newExpiry);

    void extendAccess(@NotNull String token, long newExpiry);

    @Nullable BetaAccess testAccess(@NotNull UUID player);

    @Nullable BetaAccess findAccess(@NotNull String token);
}
