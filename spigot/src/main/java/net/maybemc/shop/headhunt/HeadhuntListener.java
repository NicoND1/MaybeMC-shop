package net.maybemc.shop.headhunt;

import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.product.Product;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.function.Consumer;

/**
 * @author Nico_ND1
 */
public class HeadhuntListener implements Listener {
    private static final Vector[] DIRECTIONS = new Vector[] {
        new Vector(0, 0, 1), new Vector(0, 0, -1), new Vector(1, 0, 0), new Vector(-1, 0, 0),
        new Vector(1, 0, 1), new Vector(1, 0, -1), new Vector(-1, 0, 1), new Vector(-1, 0, -1)
    };

    private final HeadhuntService service;

    public HeadhuntListener(HeadhuntService service) {
        this.service = service;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        List<SpawnedHeadhuntHead> spawnedHeads = service.getSpawnedHeads();
        if (spawnedHeads == null) {
            return;
        }

        for (SpawnedHeadhuntHead spawnedHead : spawnedHeads) {
            Location location = spawnedHead.getLocation();
            if (!location.getWorld().equals(to.getWorld())) {
                continue;
            }

            if (testDistance(from, location, false) || testDistance(to, location, true)) {
                tryCollect(event.getPlayer(), spawnedHead);
                break;
            }
        }
    }

    private boolean testDistance(Location from, Location to, boolean testDirections) {
        if (testDistance_(from, to)) {
            return true;
        }

        if (testDirections) {
            for (Vector direction : DIRECTIONS) {
                if (testDistance_(from.clone().add(direction), to)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean testDistance_(Location from, Location to) {
        return from.getBlockX() == to.getBlockX() &&
            Math.abs(from.getBlockY() - to.getBlockY()) <= 1.8 &&
            from.getBlockZ() == to.getBlockZ();
    }

    private void tryCollect(Player player, SpawnedHeadhuntHead spawnedHead) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        UserScope<Headhunter> userScope = user.getUserScope(HeadhuntService.SCOPE_KEY);

        Consumer<Headhunter> headhunterConsumer = headhunter -> {
            if (headhunter != null) {
                if (headhunter.hasCollectedHead(spawnedHead.getComponentName(), spawnedHead.getId())) {
                    spawnedHead.getHologram().removeFor(player);
                    return;
                }

                headhunter.collectHead(spawnedHead.getComponentName(), spawnedHead.getId());
                userScope.publish(PublisherType.DATABASE);

                spawnedHead.getHologram().removeFor(player);

                Headhunt activeHeadhunt = service.getActiveHeadhunt();
                activeHeadhunt.getCollectSound().play(player);
                giveReward(player, user, headhunter);
            } else {
                ShopPlugin.LOGGER.warning("Tried to collect spawned head but headhunter was null");
            }
        };

        if (userScope.hasValueLoaded()) {
            Headhunter headhunter = userScope.getValueSyncSilent();
            headhunterConsumer.accept(headhunter);
        } else {
            Futures.addCallback(userScope.loadValue(), headhunterConsumer::accept, HelperExecutors.sync());
        }
    }

    private void giveReward(Player player, User user, Headhunter headhunter) {
        LanguagePack languagePack = JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
        int foundCount = headhunter.countCollectedHeads(service.getOwnComponentName());
        int totalCount = service.getActiveHeadhunt().countComponentHeads(service.getOwnComponentName());

        Product reward = service.getRandomReward();
        reward.giveTo(user);

        player.spigot().sendMessage(new ComponentBuilder()
            .append(languagePack.translate(user, "headhunt-collect-head-reward", reward.translateName(user), foundCount, totalCount))
            .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/headhunt"))
            .create());
    }
}
