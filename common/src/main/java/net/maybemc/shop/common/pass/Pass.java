package net.maybemc.shop.common.pass;

import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.List;

/**
 * @author Nico_ND1
 */
public interface Pass {
    int getId();

    @NotNull
    String getName();

    @NotNull
    Date getStartTime();

    @NotNull
    Date getEndTime();

    @NotNull
    List<PassLevel> getLevels();

    @NotNull
    List<PassReward> getRewards();
}
