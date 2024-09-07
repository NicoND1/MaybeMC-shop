package net.maybemc.shop.common.pass;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author Nico_ND1
 */
public record PassProgressContext(
    @NotNull Pass pass,
    @NotNull PassProgress progress,
    @NotNull PassLevel currentLevel,
    @Nullable PassLevel nextLevel
) {
    public static @NotNull PassProgressContext of(@NotNull Pass pass, @NotNull PassProgress progress) {
        PassLevel currentLevel = pass.getLevel(progress);
        PassLevel nextLevel = pass.findLevel(currentLevel.getLevel() + 1).orElse(null);
        return new PassProgressContext(pass, progress, currentLevel, nextLevel);
    }

    public double getExperienceForNextLevel() {
        if (nextLevel() == null) {
            return 0D;
        }

        double currentExperience = progress().getExperience();
        return nextLevel().getExperience() - currentExperience;
    }
}
