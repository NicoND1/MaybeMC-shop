package net.maybemc.shop.common.pass;

import com.google.common.base.Preconditions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import net.maybemc.meybee.api.json.ConfigIgnored;
import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Nico_ND1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public final class PassProgress {
    private UUID player;
    private int passId;
    private double experience;
    private Date startTime;
    private Set<Integer> collectedRewards;

    @ConfigIgnored
    private final Lock localEditLock = new ReentrantLock();
    private double localExperience;

    public double getExperience() {
        try {
            this.localEditLock.lock();

            return this.experience + this.localExperience;
        } finally {
            this.localEditLock.unlock();
        }
    }

    public void addExperience(double amount) {
        try {
            this.localEditLock.lock();

            this.localExperience += amount;
        } finally {
            this.localEditLock.unlock();
        }
    }

    public double flush() {
        try {
            this.localEditLock.lock();

            double localExperience = this.localExperience;
            this.experience += localExperience;
            this.localExperience = 0;
            return localExperience;
        } finally {
            this.localEditLock.unlock();
        }
    }

    public boolean hasCollectedReward(@NotNull PassReward reward) {
        Preconditions.checkNotNull(reward.getId(), "Reward ID cannot be null");

        try {
            this.localEditLock.lock();

            return this.collectedRewards.contains(reward.getId());
        } finally {
            this.localEditLock.unlock();
        }
    }

    public void onRewardCollected(@NotNull PassReward reward) {
        Preconditions.checkNotNull(reward.getId(), "Reward ID cannot be null");

        try {
            this.localEditLock.lock();

            this.collectedRewards.add(reward.getId());
        } finally {
            this.localEditLock.unlock();
        }
    }
}
