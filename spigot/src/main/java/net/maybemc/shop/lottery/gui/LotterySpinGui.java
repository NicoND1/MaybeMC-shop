package net.maybemc.shop.lottery.gui;

import me.lucko.helper.Schedulers;
import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.scheduler.HelperExecutors;
import me.lucko.helper.scheduler.Task;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.LotteryWinEvent;
import net.maybemc.shop.lottery.LotteryWinListener;
import net.maybemc.shop.lottery.RandomItems;
import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.shop.lottery.item.bundle.LotteryItemBundle;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.playersynchro.player.SyncedPlayer;
import net.maybemc.playersynchro.spigot.PlayerSynchronizationPlugin;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class LotterySpinGui extends Gui {
    public static final Random RANDOM = new SecureRandom();

    private final User user;
    private final LanguagePack languagePack;
    private final LotteryChest chest;
    private final Runnable giveBackRunnable;

    private LotteryItem[] totalItems;
    private int winCursor;
    private int cursor = 0;

    private Delay[] delays;
    private int delayCursor = 0;
    private int tick = 0, delayTick = 0;
    private int maxDistanceForSecondLastDelay;
    private boolean canEnterSecondLastDelay;
    private int maxDistanceForWinEnable;
    private boolean canWin;

    private final Task task;
    private int winGuiDelay;
    private LotteryItem.GiveResult giveResult;
    private boolean won;

    public LotterySpinGui(Player player, LanguagePack languagePack, LotteryChest chest, Runnable giveBackRunnable) {
        super(player, 5, languagePack.translate(player.getUniqueId(), "lottery-spin-gui-title"));
        this.user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        this.languagePack = languagePack;
        this.chest = chest;
        this.giveBackRunnable = giveBackRunnable;

        pollItems();

        int offset = calculateProbabilityOffset();
        delays = new Delay[7];
        for (int i = 0; i < delays.length; i++) {
            delays[i] = getRandomDelay(i, delays, offset);
        }

        maxDistanceForSecondLastDelay = random(7, 10);
        maxDistanceForWinEnable = random(2, 4);

        task = Schedulers.sync().runRepeating(this::tick, 1L, 1L);
        bind(this::onClose);
    }

    private void onClose() {
        task.close();
        win();
    }

    private void pollItems() {
        Pair<List<LotteryItem>, Integer> pair = RandomItems.pollItems(chest);
        totalItems = pair.getKey().toArray(new LotteryItem[0]);
        winCursor = pair.getValue();
    }

    private int totalTick;

    private void tick() {
        if (winGuiDelay > 0) {
            if (--winGuiDelay == 0) {
                task.close();

                Gui nextGui = new LotteryWinGui(getPlayer(), languagePack, chest, getWin(), giveResult);
                nextGui.open();
            }
            return;
        }

        delayTick++;
        totalTick++;
        if (tick++ >= getCurrentDelay().delay()) {
            moveCursorToNext();
            tick = 0;

            if (delayTick >= getCurrentDelay().ticksNeeded()) {
                if (delayCursor == delays.length - 2) {
                    if (canEnterSecondLastDelay) {
                        delayCursor++;
                        delayTick = 0;
                    }
                } else {
                    delayCursor++;
                    delayTick = 0;
                }
            }
        }

        if (!canEnterSecondLastDelay && delayCursor == delays.length - 2) {
            int distance = getSimpleDistanceToWonItem(cursor);
            if (distance < maxDistanceForSecondLastDelay) {
                canEnterSecondLastDelay = true;
            }
        }

        // TODO: more randomness to create more tension (esp. in the end)
        /*if (!canEnterSecondLastDelay && delayCursor == delays.length - 2) {
            if (cursor > totalItems.length - maxDistanceForSecondLastDelay) {
                canEnterSecondLastDelay = true;
                delayCursor++;
            }
        } else if (!canWin && delayCursor == delays.length - 1) {
            if (cursor > totalItems.length - maxDistanceForWinEnable) {
                canWin = true;
            }
        }*/
    }

    private void moveCursorToNext() {
        if (cursor-- <= 0) {
            cursor = totalItems.length;
        }
        /*if (cursor++ >= totalItems.length) {
            cursor = 0;
        }*/

        getPlayer().playSound(getPlayer(), Sound.BLOCK_AMETHYST_BLOCK_PLACE, 1F, 1F);
        redraw();

        if (delayCursor >= delays.length - 2) {
            if (cursor == winCursor) {
                win();
            }
        }
    }

    private void drawItems() {
        int slot = 18;
        for (int i = cursor - 4; i <= cursor + 4; i++) {
            drawItem(slot++, i);
        }
    }

    private void drawItem(int slot, int index) {
        LotteryItem itemAt = getItemAt(index);
        setItem(slot - 9, ItemStackBuilder.of(itemAt.getRarity().getGlassItem()).name(" ").buildItem().build());
        setItem(slot, ItemStackBuilder.of(itemAt.buildIcon(user)).buildItem().build());
        setItem(slot + 9, ItemStackBuilder.of(itemAt.getRarity().getGlassItem()).name(" ").buildItem().build());
    }

    private LotteryItem getItemAt(int index) {
        if (index < 0) {
            index = totalItems.length + index;
        } else if (index >= totalItems.length) {
            index = (totalItems.length - index) * -1;
        }
        return totalItems[index];
    }

    private Delay getCurrentDelay() {
        if (delayCursor >= delays.length - 1) {
            return delays[delays.length - 1];
        }
        return delays[delayCursor];
    }

    private int calculateProbabilityOffset() {
        Map<Double, Integer> configMap = new HashMap<>();
        configMap.put(1.0D, -2);
        configMap.put(0.8D, -1);
        configMap.put(0.7D, 0);
        configMap.put(0.4D, 2);
        configMap.put(0.2D, 4);
        configMap.put(0.1D, 7);
        configMap.put(0.05D, 10);

        double lowestProbability = 1.0D;
        int offset = 0;
        for (Map.Entry<Double, Integer> entry : configMap.entrySet()) {
            if (getWin().getProbability() < entry.getKey() && getWin().getProbability() < lowestProbability) {
                lowestProbability = entry.getKey();
                offset = entry.getValue();
            }
        }

        Map<Integer, Integer> distanceConfigMap = new HashMap<>();
        distanceConfigMap.put(0, 8);
        distanceConfigMap.put(1, 6);
        distanceConfigMap.put(2, 3);
        distanceConfigMap.put(3, 1);
        Pair<Integer, Double> closestRareItem = getClosestRareItem(0.2D);
        offset += distanceConfigMap.getOrDefault(closestRareItem.getKey(), 0);
        offset += (int) (configMap.getOrDefault(closestRareItem.getValue(), 0) * 0.75D);
        return offset;
    }

    private Pair<Integer, Double> getClosestRareItem(double maxProbability) {
        int lowestDistance = Integer.MAX_VALUE;
        double probability = 1.0D;
        for (int i = 0; i < totalItems.length; i++) {
            LotteryItem item = totalItems[i];
            int distance = getDistanceToWonItem(i);
            if (distance < lowestDistance && item.getProbability() < maxProbability) {
                lowestDistance = distance;
                probability = item.getProbability();
            }
        }
        return Pair.of(lowestDistance, probability);
    }

    private int getDistanceToWonItem(int index) {
        return Math.min(distanceToItem(index, winCursor), distanceToItem(winCursor, index));
    }

    private int distanceToItem(int fromIndex, int toIndex) {
        return ((toIndex - fromIndex) + totalItems.length) % totalItems.length;
    }

    private int getSimpleDistanceToWonItem(int index) {
        int distance = 0;
        for (int i = index; i < totalItems.length; i++) {
            if (i == winCursor) {
                return distance;
            }
            distance++;
        }

        for (int i = 0; i <= winCursor; i++) {
            if (i == winCursor) {
                return distance;
            }
            distance++;
        }
        return distance;
    }

    @Override
    public void redraw() {
        if (isFirstDraw()) {
            setItem(4, ItemStackBuilder.of(Material.PLAYER_HEAD)
                .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTllOTM4MTgxZDhjOTZiNGY1OGY2MzMyZDNkZDIzM2VjNWZiODUxYjVhODQwNDM4ZWFjZGJiNjE5YTNmNWYifX19")
                .name(" ")
                .buildItem().build());
            setItem(40, ItemStackBuilder.of(Material.PLAYER_HEAD)
                .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGZlYjM5ZDcxZWY4ZTZhNDI2NDY1OTMzOTNhNTc1M2NlMjZhMWJlZTI3YTBjYThhMzJjYjYzN2IxZmZhZSJ9fX0=")
                .name(" ")
                .buildItem().build());
        }

        drawItems();
    }

    private void win() {
        if (won) {
            return;
        }
        won = true;
        getPlayer().playSound(getPlayer(), Sound.ENTITY_PLAYER_LEVELUP, 1F, 1F);

        winGuiDelay = 10;

        CompletableFuture<LotteryItem.GiveResult> giveResult;
        try {
            giveResult = getWin().give(user);
        } catch (Exception exception) {
            exception.printStackTrace();
            getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-spin-won-error"));
            giveBackRunnable.run();
            return;
        }

        LotteryWinEvent event = new LotteryWinEvent(chest, getWin());
        Bukkit.getPluginManager().callEvent(event);

        Futures.addCallback(giveResult, new FutureCallback<>() {
            @Override
            public void onSuccess(LotteryItem.GiveResult giveResult) {
                LotterySpinGui.this.giveResult = giveResult;

                switch (giveResult) {
                    case SUCCESS -> {
                        if (getWin() instanceof LotteryItemBundle lotteryItemBundle) {
                            lotteryItemBundle.sendWinMessage(getPlayer());
                        } else {
                            getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-spin-won", getWin().translateName(getPlayer().getUniqueId())));
                        }
                        playAnimation();
                    }
                    case DOUBLED -> {
                        getWin().getConsolationPrice().giveTo(user);
                        getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-spin-won-duplicate", getWin().translateName(getPlayer().getUniqueId()), getWin().getConsolationPrice().translateName(getPlayer().getUniqueId())));
                    }
                    case ERROR -> {
                        getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-spin-won-error"));
                        giveBackRunnable.run();
                    }
                }
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                FutureCallback.super.onFailure(throwable);
                getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-spin-won-error"));
                giveBackRunnable.run();
            }
        }, HelperExecutors.sync());
    }

    private void playAnimation() {
        PlayerSynchronizationPlugin synchronizationPlugin = JavaPlugin.getPlugin(PlayerSynchronizationPlugin.class);
        if (synchronizationPlugin.isDisabled()) {
            playAnimationLocal();
        } else {
            Optional<SyncedPlayer> syncedPlayerOptional = synchronizationPlugin.getSyncedPlayer(user.getUniqueId());
            if (syncedPlayerOptional.isPresent()) {
                Map<String, String> dataMap = new HashMap<>();
                dataMap.put("chest-id", chest.getId());
                dataMap.put("win-index", Integer.toString(chest.getItems().indexOf(getWin()))); // TODO: win index is (currently) always -1

                SyncedPlayer syncedPlayer = syncedPlayerOptional.get();
                syncedPlayer.executeCustomAction("lottery-win-animation", dataMap);
            } else {
                playAnimationLocal();
            }
        }
    }

    private void playAnimationLocal() {
        LotteryWinListener winListener = Meybee.getInstance().getProvider(LotteryWinListener.class);
        winListener.playAnimation(getPlayer().getLocation(), user, chest, getWin());
    }

    private Delay getRandomDelay(int index, Delay[] array, int offset) {
        if (index <= 2) {
            return new Delay(random(20, 30) + random(offset - 3, offset + 3), index > 1 ? random(1, 2) : 1);
        } else if (index == 3) {
            return new Delay(random(30, 40) + random(offset - 3, offset + 3), random(3, 4));
        } else if (index == 4) {
            return new Delay(random(offset + 15, offset + 20) + array[index - 1].ticksNeeded(), 7);
        } else if (index == 5) {
            return new Delay(random(offset + 15, offset + 25) + array[index - 1].ticksNeeded(), 8);
        } else if (index == 6) {
            return new Delay(random(10, 25) + array[index - 1].ticksNeeded(), 14);
        } else if (index == 7) {
            return new Delay(random(20, 30) + array[index - 1].ticksNeeded(), 19);
        }
        throw new RuntimeException("unreachable");
    }

    public static int random(int min, int max) {
        return RANDOM.nextInt(max + 1 - min) + min;
    }

    private LotteryItem getWin() {
        return totalItems[winCursor];
    }

    private record Delay(int ticksNeeded, int delay) {
    }
}
