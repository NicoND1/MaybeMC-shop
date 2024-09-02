package net.maybemc.shop.headhunt;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.product.Product;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @author Nico_ND1
 */
public class HeadhuntGui extends Gui {
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("dd.MM.yyyy");

    private final LanguagePack languagePack;
    private final HeadhuntService service;
    private final Headhunter headhunter;

    public HeadhuntGui(Player player, LanguagePack languagePack, HeadhuntService service, Headhunter headhunter) {
        super(player, 5, languagePack.translate(player.getUniqueId(), "headhunt-gui-title"));
        this.languagePack = languagePack;
        this.service = service;
        this.headhunter = headhunter;

        bind(this::publish);
    }

    public static void openGui(Player player) {
        LanguagePack languagePack = JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
        HeadhuntService service = Meybee.getInstance().getProvider(HeadhuntService.class);
        Headhunt activeHeadhunt = service.getActiveHeadhunt();
        if (activeHeadhunt == null) {
            player.sendMessage(languagePack.translate(player.getUniqueId(), "headhunt-gui-open-no-active-headhunt"));
            return;
        }

        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        Futures.addCallback(user.getUserScope(HeadhuntService.SCOPE_KEY).loadValue(), headhunter -> {
            Gui gui = new HeadhuntGui(player, languagePack, service, headhunter);
            gui.open();
        }, HelperExecutors.sync(), 10L, TimeUnit.SECONDS);
    }

    private void publish() {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(getPlayer().getUniqueId());
        user.getUserScope(HeadhuntService.SCOPE_KEY).publish(PublisherType.DATABASE, headhunter);
    }

    @Override
    public void redraw() {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(getPlayer().getUniqueId());

        if (isFirstDraw()) {
            GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
            designConfig.drawGlass(this, user, 0, 4);
        }

        Headhunt activeHeadhunt = service.getActiveHeadhunt();

        String startTime = DATE_FORMAT.format(activeHeadhunt.getStartTime());
        String endTime = DATE_FORMAT.format(activeHeadhunt.getEndTime());
        setItem(4, ItemStackBuilder.of(Material.FLOWER_BANNER_PATTERN)
            .hideAttributes()
            .name(languagePack.translate(user, "headhunt-gui-info-name", startTime, endTime))
            .lore(languagePack.translate(user, "headhunt-gui-info-lore", startTime, endTime).split("\n"))
            .buildItem().build());

        AtomicBoolean allCollectable = new AtomicBoolean(!service.getComponents().isEmpty());
        for (HeadhuntComponent component : service.getComponents()) {
            String componentName = languagePack.translate(user, "headhunt-component-" + component.getName());
            int foundCount = headhunter.countCollectedHeads(component.getName());
            int totalCount = activeHeadhunt.countComponentHeads(component.getName());
            AtomicBoolean collectable = new AtomicBoolean(foundCount >= totalCount);
            if (!collectable.get()) {
                allCollectable.set(false);
            }

            // Check if the component has a reward later, so collect all still works
            if (!activeHeadhunt.getComponentRewards().containsKey(component.getName())) {
                collectable.set(false);
            }

            double percentageFound = (double) foundCount / totalCount;

            String collectState = translateState(component.getName(), collectable.get());
            String products = activeHeadhunt.getComponentRewards().get(component.getName()).stream()
                .map(product -> product.translateName(user))
                .collect(Collectors.joining(languagePack.translate(user, "headhunt-gui-collect-rewards-separator")));
            setItem(component.getSlot(), ItemStackBuilder.of(component.getIcon().clone())
                .amount(Math.max(1, totalCount))
                .hideAttributes()
                .name(languagePack.translate(getPlayer().getUniqueId(), "headhunt-gui-collect-component-" + collectState + "-name", componentName, foundCount, totalCount, percentageFound, products))
                .lore(languagePack.translate(getPlayer().getUniqueId(), "headhunt-gui-collect-component-" + collectState + "-lore", componentName, foundCount, totalCount, percentageFound, products).split("\n"))
                .build(ClickType.LEFT, () -> {
                    if (collectable.get()) {
                        collectComponent(activeHeadhunt.getComponentRewards().get(component.getName()), component.getName());
                        redraw();
                    }
                }));
        }

        String collectAllState = translateState("all", allCollectable.get());
        setItem(40, ItemStackBuilder.of(Material.RAW_GOLD)
            .name(languagePack.translate(getPlayer().getUniqueId(), "headhunt-gui-collect-all-" + collectAllState + "-name"))
            .lore(languagePack.translate(getPlayer().getUniqueId(), "headhunt-gui-collect-all-" + collectAllState + "-lore").split("\n"))
            .build(ClickType.LEFT, () -> {
                if (allCollectable.get()) {
                    collectComponent(activeHeadhunt.getFinishRewards(), "all");
                    redraw();
                }
            }));
    }

    private void collectComponent(List<Product> rewards, String componentName) {
        if (headhunter.hasCollectedComponent(componentName)) {
            getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "headhunt-gui-collect-rewards-already-collected"));
            return;
        }

        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(getPlayer().getUniqueId());
        for (Product finishReward : rewards) {
            finishReward.giveTo(user);
        }

        String products = rewards.stream()
            .map(product -> product.translateName(user))
            .collect(Collectors.joining(languagePack.translate(user, "headhunt-gui-collect-rewards-separator")));
        getPlayer().sendMessage(languagePack.translate(user, "headhunt-gui-collect-rewards", products, rewards.size()));

        headhunter.collectComponent(componentName);
        getPlayer().playSound(getPlayer(), Sound.ENTITY_PLAYER_LEVELUP, 1F, 1F);
    }

    private String translateState(String componentName, boolean collectable) {
        boolean collected = headhunter.hasCollectedComponent(componentName);
        if (collectable) {
            if (collected) {
                return "collected";
            } else {
                return "collectable";
            }
        } else {
            return "not-collectable";
        }
    }
}
