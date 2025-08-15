package net.maybemc.shop.lottery.gui;

import me.lucko.helper.Schedulers;
import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.scheduler.HelperExecutors;
import me.lucko.helper.scheduler.Task;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.playersynchro.player.SyncedPlayer;
import net.maybemc.playersynchro.spigot.PlayerSynchronizationPlugin;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.LotteryWinEvent;
import net.maybemc.shop.lottery.LotteryWinListener;
import net.maybemc.shop.lottery.RandomItems;
import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.shop.lottery.item.bundle.LotteryItemBundle;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.security.SecureRandom;
import java.util.Arrays;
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

    private LootBoxAnimation lootBoxAnimation;

    private final Task task;
    private int winGuiDelay;
    private LotteryItem.GiveResult giveResult;
    private boolean won;
    private double speed;

    public LotterySpinGui(Player player, LanguagePack languagePack, LotteryChest chest, Runnable giveBackRunnable) {
        super(player, 5, languagePack.translate(player.getUniqueId(), "lottery-spin-gui-title"));
        this.user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        this.languagePack = languagePack;
        this.chest = chest;
        this.giveBackRunnable = giveBackRunnable;

        pollItems();

        task = Schedulers.sync().runRepeating(this::tick, 1L, 1L);
        bind(this::onClose);

        startAnimation();
    }

    private void startAnimation() {
        lootBoxAnimation = new LootBoxAnimation(Arrays.asList(this.totalItems), this.winCursor)
            .onPositionUpdate(this::updateDisplay)
            .onSpeedChange(speed -> this.speed = speed)
            .onComplete(this::win);
        lootBoxAnimation.start();
    }

    private void updateDisplay(int position) {
        cursor = position + 2;
        redraw();
        playTickSound();
    }

    private void playTickSound() {
        float pitch = (float) Math.max(0.5, Math.min(2.0, speed * 10));
        float volume = Math.max(0.1f, Math.min(0.8f, (float) speed * 2));

        getPlayer().playSound(getPlayer().getLocation(), Sound.BLOCK_AMETHYST_BLOCK_PLACE, volume, pitch);
    }

    private void onClose() {
        task.close();
        lootBoxAnimation.stop();
        win();
    }

    private void pollItems() {
        Pair<List<LotteryItem>, Integer> pair = RandomItems.pollItems(chest);
        totalItems = pair.getKey().toArray(new LotteryItem[0]);
        winCursor = pair.getValue();
    }

    private void tick() {
        if (winGuiDelay > 0) {
            if (--winGuiDelay == 0) {
                task.close();

                Gui nextGui = new LotteryWinGui(getPlayer(), languagePack, chest, getWin(), giveResult);
                nextGui.open();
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
        while (index < 0) {
            index += totalItems.length;
        }
        index = index % totalItems.length;

        return totalItems[index];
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

    public static int random(int min, int max) {
        return RANDOM.nextInt(max + 1 - min) + min;
    }

    private LotteryItem getWin() {
        return totalItems[winCursor];
    }
}
