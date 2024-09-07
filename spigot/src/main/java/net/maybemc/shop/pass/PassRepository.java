package net.maybemc.shop.pass;

import net.maybemc.meybee.api.user.scope.UserScopeKey;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassProgress;
import net.maybemc.shop.common.pass.PassReward;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public interface PassRepository {
    @NotNull
    Optional<Pass> getCurrentPass();

    default @Nullable Pass currentPass() {
        return getCurrentPass().orElse(null);
    }

    @NotNull
    CompletableFuture<Void> collectReward(@NotNull Pass pass, @NotNull UUID player, @NotNull PassReward reward);

    @NotNull
    UserScopeKey<PassProgress> progressScopeKey();
}
