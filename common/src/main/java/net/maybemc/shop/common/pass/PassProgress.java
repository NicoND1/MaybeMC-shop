package net.maybemc.shop.common.pass;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
public interface PassProgress {
    @NotNull
    UUID getPlayer();

    double getExperience();
}
