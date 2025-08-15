package net.maybemc.shop.lottery.gui;

import net.maybemc.shop.ShopPlugin;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.function.Consumer;

/**
 * Mathematical loot box animation with predetermined outcome Uses smooth easing functions to create authentic
 * CS:GO-style deceleration
 *
 * @author Claude.ai
 */
public class LootBoxAnimation {

    // Animation parameters - tune these for different feels
    private static final double ANIMATION_DURATION_SECONDS = 4.5;  // Total animation time
    private static final double DECELERATION_STRENGTH = 2.0;       // Deceleration curve strength
    private static final int MIN_EXTRA_ROTATIONS = 2;              // Minimum full rotations before landing
    private static final int MAX_EXTRA_ROTATIONS = 3;              // Maximum full rotations before landing
    private static final int MAX_END_DELAY_TICKS = 8;              // Maximum delay at the end (configurable)

    private final List<?> items;
    private final int targetIndex;
    private final double totalDurationTicks;
    private final int totalDistance;
    private final Plugin plugin;
    private final int maxEndDelayTicks;

    // Animation state
    private int currentTick;
    private int currentPosition;
    private boolean isRunning;
    private boolean hasReachedTarget;
    private BukkitTask animationTask;

    // Callbacks
    private Consumer<Integer> onPositionUpdate;
    private Runnable onAnimationComplete;
    private Consumer<Double> onSpeedChange; // For sound effects

    public LootBoxAnimation(List<?> items, int targetIndex) {
        this.plugin = JavaPlugin.getPlugin(ShopPlugin.class);
        this.items = items;
        this.targetIndex = targetIndex;
        this.maxEndDelayTicks = MAX_END_DELAY_TICKS;
        this.totalDurationTicks = ANIMATION_DURATION_SECONDS * 20; // Convert to ticks
        this.totalDistance = calculateTotalDistance();
        this.currentTick = 0;
        this.currentPosition = 0;
        this.isRunning = false;
        this.hasReachedTarget = false;
    }

    /**
     * Calculate total distance the animation will travel This ensures we land exactly on the predetermined target
     */
    private int calculateTotalDistance() {
        // Random number of extra full rotations for drama
        int extraRotations = MIN_EXTRA_ROTATIONS +
            (int) (Math.random() * (MAX_EXTRA_ROTATIONS - MIN_EXTRA_ROTATIONS + 1));

        // Calculate exact distance to land on target
        // No random offset to prevent position jumping
        return (extraRotations * items.size()) + targetIndex;
    }

    /**
     * Smooth easing function - creates the CS:GO deceleration feel Uses a single smooth curve that starts fast and
     * gradually slows down
     */
    private double calculateEasedProgress(double normalizedTime) {
        // Start fast, then gradually decelerate - classic ease-out curve
        return 1 - Math.pow(1 - normalizedTime, DECELERATION_STRENGTH);
    }

    /**
     * Calculate current animation position and next delay
     */
    private AnimationFrame calculateCurrentFrame() {
        if (currentTick >= totalDurationTicks) {
            return new AnimationFrame(targetIndex, -1, 0, true); // Animation complete
        }

        // Calculate progress and eased progress
        double progress = currentTick / totalDurationTicks;
        double easedProgress = calculateEasedProgress(progress);

        // Current distance traveled
        double currentDistance = easedProgress * totalDistance;
        int rawPosition = (int) Math.floor(currentDistance);
        int newPosition = rawPosition % items.size();

        // Handle wrap-around properly - always move forward
        if (newPosition < currentPosition) {
            // We've wrapped around, which is normal - just ensure we're moving forward
            // Only prevent backwards movement if we haven't significantly advanced
            double distanceAdvanced = currentDistance - (currentTick > 0 ?
                calculateEasedProgress((currentTick - 1) / totalDurationTicks) * totalDistance : 0);

            if (distanceAdvanced < 0.1) {
                // Very small movement, keep current position
                newPosition = currentPosition;
            }
        }

        // Check if we've reached the target position
        boolean reachedTarget = (rawPosition >= totalDistance - 1) || (newPosition == targetIndex && progress > 0.9);

        if (reachedTarget) {
            // Force final position and complete immediately
            return new AnimationFrame(targetIndex, 0, 0, true);
        }

        // Calculate next frame for speed calculation
        double nextProgress = Math.min(1.0, (currentTick + 1) / totalDurationTicks);
        double nextEasedProgress = calculateEasedProgress(nextProgress);
        double nextDistance = nextEasedProgress * totalDistance;

        // Calculate speed (items per tick)
        double itemsPerTick = nextDistance - currentDistance;

        // Convert to delay with proper handling for different speeds
        int ticksUntilNext;
        if (itemsPerTick <= 0.001) {
            // Very slow - cap the delay
            ticksUntilNext = Math.min(maxEndDelayTicks, 15);
        } else if (itemsPerTick >= 3.0) {
            // Very fast - move every tick but allow multiple items per tick
            ticksUntilNext = 1;
        } else if (itemsPerTick >= 1.0) {
            // Fast - move every tick
            ticksUntilNext = 1;
        } else {
            // Moderate to slow - calculate delay
            ticksUntilNext = Math.max(1, Math.min(maxEndDelayTicks, (int) Math.round(1.0 / itemsPerTick)));
        }

        return new AnimationFrame(newPosition, ticksUntilNext, itemsPerTick, false);
    }

    /**
     * Start the animation
     */
    public void start() {
        if (isRunning) {
            return;
        }

        isRunning = true;
        currentTick = 0;
        currentPosition = 0;
        hasReachedTarget = false;
        scheduleNextFrame();
    }

    /**
     * Stop the animation
     */
    public void stop() {
        if (animationTask != null) {
            animationTask.cancel();
        }
        isRunning = false;
    }

    /**
     * Schedule the next animation frame
     */
    private void scheduleNextFrame() {
        if (!isRunning) {
            return;
        }

        AnimationFrame frame = calculateCurrentFrame();

        if (frame.isComplete) {
            // Animation finished
            currentPosition = targetIndex;
            isRunning = false;

            // Only call onPositionUpdate if we haven't reached target yet
            if (!hasReachedTarget && onPositionUpdate != null) {
                hasReachedTarget = true;
                onPositionUpdate.accept(currentPosition);
            }

            // Immediately call completion callback
            if (onAnimationComplete != null) {
                onAnimationComplete.run();
            }
            return;
        }

        // Update position if it changed
        if (frame.position != currentPosition) {
            currentPosition = frame.position;
            if (onPositionUpdate != null) {
                onPositionUpdate.accept(currentPosition);
            }

            // Check if we just reached the target position
            if (currentPosition == targetIndex && !hasReachedTarget) {
                hasReachedTarget = true;
            }
        }

        // Notify speed change for sound effects
        if (onSpeedChange != null) {
            onSpeedChange.accept(frame.speed);
        }

        // Schedule next frame
        currentTick++;

        // If delay is 0, execute immediately to prevent gaps
        if (frame.delayTicks <= 0) {
            scheduleNextFrame();
        } else {
            animationTask = Bukkit.getScheduler().runTaskLater(plugin, this::scheduleNextFrame, frame.delayTicks);
        }
    }

    // Callback setters
    public LootBoxAnimation onPositionUpdate(Consumer<Integer> callback) {
        this.onPositionUpdate = callback;
        return this;
    }

    public LootBoxAnimation onComplete(Runnable callback) {
        this.onAnimationComplete = callback;
        return this;
    }

    public LootBoxAnimation onSpeedChange(Consumer<Double> callback) {
        this.onSpeedChange = callback;
        return this;
    }

    // Getters
    public boolean isRunning() {
        return isRunning;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public int getTargetIndex() {
        return targetIndex;
    }

    public double getProgress() {
        return isRunning ? currentTick / totalDurationTicks : 1.0;
    }

    /**
     * Data class for animation frame information
     */
    private static class AnimationFrame {
        final int position;
        final int delayTicks;
        final double speed;
        final boolean isComplete;

        AnimationFrame(int position, int delayTicks, double speed, boolean isComplete) {
            this.position = position;
            this.delayTicks = delayTicks;
            this.speed = speed;
            this.isComplete = isComplete;
        }
    }
}
