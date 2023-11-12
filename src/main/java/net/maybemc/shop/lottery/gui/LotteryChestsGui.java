package net.maybemc.shop.lottery.gui;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.currency.Currency;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Map;

/**
 * @author Nico_ND1
 */
public class LotteryChestsGui extends Gui {
    private final LanguagePack languagePack;
    private final Map<LotteryChest, Currency> chests;

    public LotteryChestsGui(Player player, LanguagePack languagePack, Map<LotteryChest, Currency> chests) {
        super(player, 3, languagePack.translate(player.getUniqueId(), "lottery-chests-gui-title"));
        this.languagePack = languagePack;
        this.chests = chests;
    }

    @Override
    public void redraw() {
        GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
        if (isFirstDraw()) {
            designConfig.drawGlass(this, getPlayer(), 0, 2);

            setItem(26, ItemStackBuilder.of(Material.PLAYER_HEAD)
                .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2VkZDIwYmU5MzUyMDk0OWU2Y2U3ODlkYzRmNDNlZmFlYjI4YzcxN2VlNmJmY2JiZTAyNzgwMTQyZjcxNiJ9fX0=")
                .name(languagePack.translate(getPlayer().getUniqueId(), "lottery-chests-gui-buy-item"))
                .buildConsumer(event -> {
                    getPlayer().performCommand("shopcatalog lobby chests");
                    getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
                }));
        }

        for (Map.Entry<LotteryChest, Currency> entry : chests.entrySet()) {
            LotteryChest chest = entry.getKey();
            String chestName = languagePack.translate(getPlayer().getUniqueId(), "lottery-chest-" + chest.getId());

            Currency currency = entry.getValue();

            setItem(chest.getInventorySlot(), ItemStackBuilder.of(chest.getIcon())
                .name(languagePack.translate(getPlayer().getUniqueId(), "lottery-chests-gui-item-name", chestName, currency.getValue()))
                .lore(languagePack.translate(getPlayer().getUniqueId(), "lottery-chests-gui-item-lore", chestName, currency.getValue()).split("\n"))
                .buildConsumer(event -> {
                    if (event.isRightClick()) {
                        Gui nextGui = LotteryChestItemsGui.openGui(getPlayer(), languagePack, chest);

                        nextGui.setItem(27, ItemStackBuilder.of(designConfig.getBackItemFor(getPlayer()))
                            .buildConsumer(event1 -> {
                                LotteryChestsGui.this.open();
                                getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
                            }));
                        nextGui.open();
                        getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
                    } else if (event.isLeftClick()) {
                        if (currency.hasEnough(1)) {
                            startSpin(chest, entry.getKey());
                        } else {
                            getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-chests-gui-spin-not-enough"));
                        }
                    }
                }));
        }
    }

    private void startSpin(LotteryChest chest, LotteryChest currencyScope) {
        useChest(currencyScope, 1);

        Gui nextGui = new LotterySpinGui(getPlayer(), languagePack, chest, () -> {
            useChest(currencyScope, -1);
        });
        nextGui.open();
    }

    private void useChest(LotteryChest chest, int chestAmount) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(getPlayer().getUniqueId());
        user.getUserScope(User.WALLET_KEY).publish(PublisherType.DATABASE, Wallet.createUpdate(chest.getCurrencyKey(), -chestAmount));
    }
}
