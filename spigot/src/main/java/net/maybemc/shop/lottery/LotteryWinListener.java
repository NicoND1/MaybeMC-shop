package net.maybemc.shop.lottery;

import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.moogle.Moogle;
import net.maybemc.moogle.objects.lottery.LotteryChestOpening;
import net.maybemc.shop.lottery.config.LotteryConfig;
import net.maybemc.shop.lottery.gui.LotterySpinGui;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.playersynchro.player.SyncedPlayer;
import net.maybemc.playersynchro.schema.SyncedLocation;
import net.maybemc.playersynchro.spigot.player.event.CustomSyncedPlayerActionEvent;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.Date;
import java.util.Map;

/**
 * @author Nico_ND1
 */
public class LotteryWinListener implements Listener {
    private final LotteryConfig config;
    private final LanguagePack languagePack;

    public LotteryWinListener(LotteryConfig config, LanguagePack languagePack) {
        this.config = config;
        this.languagePack = languagePack;
        Meybee.getInstance().registerProvider(this);
    }

    @EventHandler
    public void onWin(LotteryWinEvent event) {
        Moogle moogle = Meybee.getInstance().getProvider(Moogle.class);

        LotteryChestOpening lotteryChestOpening = new LotteryChestOpening();
        lotteryChestOpening.setChestId(event.getChest().getId());
        lotteryChestOpening.setTime(new Date());
        moogle.feed(lotteryChestOpening);
    }

    @EventHandler
    public void onSyncedPlayerCustomAction(CustomSyncedPlayerActionEvent event) {
        if (!"lottery-win-animation".equals(event.getName())) {
            return;
        }

        SyncedPlayer syncedPlayer = event.getPlayer();
        User syncedUser = Meybee.getInstance().getProvider(UserRepository.class).getOfflineUser(syncedPlayer.getUniqueId());

        Map<String, String> data = event.getData();

        String chestId = data.get("chest-id");
        LotteryChest chest = config.getChest(chestId);

        int winIndex = Integer.parseInt(data.get("win-index"));
        LotteryItemInfo win = chest.getItems().get(winIndex);

        SyncedLocation syncedLocation = syncedPlayer.getLocation();
        Location location = new Location(
            Bukkit.getWorld("world"),
            syncedLocation.x(), syncedLocation.y(), syncedLocation.z(),
            syncedLocation.yaw(), syncedLocation.pitch()
        );
        playAnimation(location, syncedUser, chest, win);
    }

    public void playAnimation(Location location, User winner, LotteryChest chest, LotteryItemInfo win) {
        LotteryItemInfo.WinAnimation winAnimation = win.getWinAnimation();
        switch (winAnimation) {
            case FIREWORK -> {
                Firework firework = location.getWorld().spawn(location, Firework.class);
                FireworkMeta meta = firework.getFireworkMeta();
                FireworkEffect effect = FireworkEffect.builder()
                    .flicker(LotterySpinGui.RANDOM.nextBoolean())
                    .withColor(randomColor())
                    .trail(LotterySpinGui.RANDOM.nextBoolean())
                    .withFade(randomColor())
                    .with(FireworkEffect.Type.values()[LotterySpinGui.RANDOM.nextInt(FireworkEffect.Type.values().length)])
                    .build();
                meta.addEffect(effect);
                meta.setPower(LotterySpinGui.random(0, 1));
                firework.setFireworkMeta(meta);
            }
            case BROADCAST_MESSAGE -> {
                UserRepository userRepository = Meybee.getInstance().getProvider(UserRepository.class);
                for (User onlineUser : userRepository.getOnlineUsers()) {
                    winner.getNickFor(onlineUser).thenAcceptAsync(nick -> {
                        Player onlinePlayer = Bukkit.getPlayer(onlineUser.getUniqueId());
                        if (onlinePlayer != null) {
                            onlinePlayer.sendMessage(languagePack.translate(
                                onlineUser,
                                "lottery-spin-win-broadcast",
                                nick.getDisplayName(),
                                win.translateName(onlineUser.getUniqueId()),
                                languagePack.translate(onlineUser, "lottery-chest-" + chest.getId())
                            ));
                            onlinePlayer.playSound(onlinePlayer, Sound.ENTITY_ENDER_DRAGON_AMBIENT, 0.75F, 1F);
                        }
                    }, HelperExecutors.sync());
                }
            }
        }
    }

    private Color randomColor() {
        return Color.BLUE;
    }

}
