package net.maybemc.shop.lottery.spawnchest;

import com.comphenix.packetwrapper.wrappers.play.clientbound.WrapperPlayServerBlockAction;
import com.comphenix.protocol.wrappers.BlockPosition;
import me.lucko.helper.Schedulers;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologram;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologramLine;
import net.maybemc.meybee.spigot.hologram.spigot.SpigotHologram;
import net.maybemc.meybee.spigot.hologram.spigot.SpigotHologramLine;
import net.maybemc.meybee.spigot.hologram.update.TimedUpdateStrategy;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.config.LotteryConfig;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class LotterySpawnChest implements Listener, Runnable {
    private final Location chestLocation;
    private final LotteryConfig config;

    private final Item[] animationItems;
    private int animationIndex;
    private int schedulerTick;
    private final User animationDummyUser;
    private boolean titleFlicker;

    public LotterySpawnChest(LotteryConfig config, LanguagePack languagePack) {
        this.chestLocation = config.getChestWarp().toLocation();
        this.config = config;

        this.animationItems = new Item[config.getAnimationItemAmount()];

        Bukkit.getPluginManager().registerEvents(this, JavaPlugin.getPlugin(ShopPlugin.class));
        Schedulers.sync().runRepeating(this, 4, 4);

        DistanceHologram hologram = new DistanceHologram(chestLocation.clone().add(0.5, .1, 0.5), 50.0D);
        hologram.addLine(DistanceHologramLine.create(0, user -> {
            return languagePack.translate(user, "lottery-title-footer");
        }));
        hologram.addLine(DistanceHologramLine.create(1, user -> {
            return languagePack.translate(user, "lottery-title-header-" + (titleFlicker ? "1" : "2"));
        }, new TimedUpdateStrategy(1L, TimeUnit.SECONDS) {
            @Override
            public void onUpdate() {
                super.onUpdate();
                titleFlicker = !titleFlicker;
            }
        }));
        hologram.spawn();

        this.animationDummyUser = Meybee.getInstance().getProvider(UserRepository.class).getOfflineUser(UUID.randomUUID());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || !event.hasBlock()) {
            return;
        }

        if (chestLocation.getBlock().equals(event.getClickedBlock())) {
            event.getPlayer().performCommand("openlottery");
            event.setCancelled(true);
        }
    }

    @Override
    public void run() {
        spawnAnimationItem();

        if (schedulerTick++ % 5 == 0) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                WrapperPlayServerBlockAction wrapper = new WrapperPlayServerBlockAction();
                wrapper.setBlock(chestLocation.getBlock().getType());
                wrapper.setPos(new BlockPosition(chestLocation.toVector()));
                wrapper.setB0(1);
                wrapper.setB1(1);
                wrapper.sendPacket(onlinePlayer);
            }
        }
    }

    private void spawnAnimationItem() {
        if (animationIndex >= animationItems.length) {
            animationIndex = 0;
        }

        Item item = animationItems[animationIndex];
        if (item != null && !item.isDead()) {
            item.remove();
        }

        ItemStack itemStack = getRandomItem();
        item = animationItems[animationIndex] = chestLocation.getWorld().dropItemNaturally(chestLocation.clone().add(0, .4, 0), itemStack);
        item.setPickupDelay(100000);

        animationIndex++;
    }

    private ItemStack getRandomItem() {
        LotteryChest lotteryChest = config.getChests().get(RandomUtils.nextInt(0, config.getChests().size()));
        LotteryItemInfo lotteryItem = lotteryChest.getItems().get(RandomUtils.nextInt(0, lotteryChest.getItems().size()));
        return lotteryItem.getIcon(animationDummyUser);
    }
}
