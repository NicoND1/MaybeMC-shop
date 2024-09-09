package net.maybemc.shop.common.pass;

import com.google.common.base.Preconditions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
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
    private static final Lock LOCK = new ReentrantLock();

    private UUID player;
    private int passId;
    private double experience;
    private Date startTime;
    private Set<Integer> collectedRewards;

    private double localExperience;

    public double getExperience() {
        try {
            LOCK.lock();

            return this.experience + this.localExperience;
        } finally {
            LOCK.unlock();
        }
    }

    public void addExperience(double amount) {
        try {
            LOCK.lock();

            this.localExperience += amount;
        } finally {
            LOCK.unlock();
        }
    }

    public double flush() {
        try {
            LOCK.lock();

            double localExperience = this.localExperience;
            this.experience += localExperience;
            this.localExperience = 0;
            return localExperience;
        } finally {
            LOCK.unlock();
        }
    }

    public boolean hasCollectedReward(@NotNull PassReward reward) {
        Preconditions.checkNotNull(reward.getId(), "Reward ID cannot be null");

        try {
            LOCK.lock();

            return this.collectedRewards.contains(reward.getId());
        } finally {
            LOCK.unlock();
        }
    }

    public void onRewardCollected(@NotNull PassReward reward) {
        Preconditions.checkNotNull(reward.getId(), "Reward ID cannot be null");

        try {
            LOCK.lock();

            this.collectedRewards.add(reward.getId());
        } finally {
            LOCK.unlock();
        }
    }
}
