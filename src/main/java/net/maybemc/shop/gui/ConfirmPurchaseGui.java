package net.maybemc.shop.gui;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import net.maybemc.shop.product.Product;
import net.maybemc.shop.product.currency.CurrencyProduct;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class ConfirmPurchaseGui extends CommonGui {
    private final Gui previousGui;

    private final Product product;
    private final CurrencyProduct price;

    public ConfirmPurchaseGui(Player player, LanguagePack languagePack, Gui previousGui, Product product, CurrencyProduct price) {
        super(player, 3, languagePack, "confirm-purchase-gui-title");
        this.previousGui = previousGui;
        this.product = product;
        this.price = price;
    }

    @Override
    public void redraw() {
        GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
        if (isFirstDraw()) {
            designConfig.drawGlass(this, user, 0, 2);
            setItem(18, ItemStackBuilder.of(designConfig.getBackItemFor(user)).buildConsumer(event -> {
                previousGui.open();
                getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
            }));
        }

        if (product.bundlePrices()) {
            setItem(11, product.iconBuilder(user).buildItem().build());

            int slot = 13;
            for (CurrencyProduct possiblePrice : product.getPossiblePrices()) {
                setItem(slot++, possiblePrice.iconBuilder(user).clearLore().buildItem().build());
            }
        } else {
            setItem(12, product.iconBuilder(user).buildItem().build());
            setItem(14, price.iconBuilder(user).clearLore().buildItem().build());
        }

        setItem(17, ItemStackBuilder.of(Material.PLAYER_HEAD)
            .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTkyZTMxZmZiNTljOTBhYjA4ZmM5ZGMxZmUyNjgwMjAzNWEzYTQ3YzQyZmVlNjM0MjNiY2RiNDI2MmVjYjliNiJ9fX0=")
            .name(languagePack.translate(user, "confirm-purchase-gui-confirm"))
            .buildConsumer(event -> {
                close();
                Futures.addCallback(product.giveTo(user), new FutureCallback<>() {
                    @Override
                    public void onSuccess(Product.GiveResult giveResult) {
                        switch (giveResult.status()) {
                            case SUCCESS -> {
                                getPlayer().sendMessage(languagePack.translate(user, "purchase-done", product.translateName(user), price.translateName(user)));
                                price.giveTo(user);
                                getPlayer().playSound(getPlayer(), Sound.ENTITY_PLAYER_LEVELUP, 1F, 1F);
                            }
                            case ALREADY_OWNED -> {
                                getPlayer().sendMessage(languagePack.translate(user, "purchase-already-owned"));
                            }
                            case COMPENSATED -> {
                                getPlayer().sendMessage(languagePack.translate(user, "purchase-compensated", giveResult.compensation()));
                            }
                            case ERROR -> {
                                getPlayer().sendMessage(languagePack.translate(user, "purchase-error"));
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NotNull Throwable throwable) {
                        FutureCallback.super.onFailure(throwable);
                        getPlayer().sendMessage(languagePack.translate(user, "purchase-error"));
                    }
                }, HelperExecutors.sync(), 5L, TimeUnit.SECONDS);
            }));
    }
}
