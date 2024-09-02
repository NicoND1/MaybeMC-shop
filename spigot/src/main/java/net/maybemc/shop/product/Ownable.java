package net.maybemc.shop.product;

import net.maybemc.meybee.api.user.User;

import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public interface Ownable {
    CompletableFuture<Boolean> hasOwned(User user);
}
