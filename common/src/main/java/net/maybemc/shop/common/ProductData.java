package net.maybemc.shop.common;

import org.jetbrains.annotations.NotNull;

/**
 * @author Nico_ND1
 */
public record ProductData(
    @NotNull String type,
    @NotNull String jsonRaw
) {
}
