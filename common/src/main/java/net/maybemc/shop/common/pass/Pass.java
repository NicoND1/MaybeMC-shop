package net.maybemc.shop.common.pass;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author Nico_ND1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public final class Pass {
    private Integer id;
    private String name;
    private Date startTime;
    private Date endTime;
    private List<PassLevel> levels;
    private List<PassReward> rewards;

    public @NotNull PassLevel getLevel(int level) {
        return findLevel(level).orElseThrow(() -> new IllegalArgumentException("Level not found: " + level));
    }

    public @NotNull Optional<PassLevel> findLevel(int level) {
        return this.levels.stream().filter(passLevel -> passLevel.getLevel() == level).findFirst();
    }

    public @NotNull PassLevel getLevel(double experience) {
        return this.levels.stream()
            .filter(passLevel -> passLevel.getExperience() <= experience)
            .max(Comparator.comparingInt(PassLevel::getLevel))
            .orElseGet(() -> this.levels.stream().max(Comparator.comparingInt(PassLevel::getLevel)).orElseThrow());
    }

    public @NotNull PassLevel getLevel(@NotNull PassProgress progress) {
        return getLevel(progress.getExperience());
    }

    public @NotNull PassLevel getLevelById(int id) {
        return this.levels.stream().filter(passLevel -> passLevel.getId() == id).findFirst().orElseThrow(() -> new IllegalArgumentException("Level by id not found: " + id));
    }

    public @NotNull PassReward getRewardById(int id) {
        return findRewardById(id).orElseThrow(() -> new IllegalArgumentException("Reward by id not found: " + id));
    }

    public @NotNull Optional<PassReward> findRewardById(int id) {
        return this.rewards.stream().filter(reward -> reward.getId() == id).findFirst();
    }

    public @NotNull Optional<PassReward> findRewardByLevel(int level) {
        return this.rewards.stream().filter(reward -> reward.getLevels().contains(level)).findFirst();
    }
}
