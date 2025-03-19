package net.maybemc.shop.gui;

import com.google.common.collect.Lists;
import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import net.maybemc.shop.catalog.ShopCatalogCategory;
import net.maybemc.shop.product.Product;
import net.maybemc.shop.product.currency.CurrencyProduct;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.BundleMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class CatalogCategoryGui extends CommonGui implements Runnable {
    private final Gui previousGui;

    private final ShopCatalogCategory category;
    private final List<List<Product>> products;
    private int page;

    private boolean needsRedraw;
    private int currencyIndex;

    public CatalogCategoryGui(Player player, LanguagePack languagePack, Gui previousGui, ShopCatalogCategory category) {
        super(player, category.getInventoryHeight(), languagePack, String.format("catalog-%s-category-%s-title", category.getCatalogName(), category.getName()));
        this.previousGui = previousGui;
        this.category = category;
        if (category.getProducts() != null) {
            this.products = Lists.partition(category.getProducts(), category.getProductSlots().length);
        } else {
            this.products = null;
        }
    }

    @Override
    public void redraw() {
        GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
        designConfig.drawGlass(this, user, 0, category.getInventoryHeight() - 1);
        setItem(4, category.iconBuilder(user).buildItem().build());
        if (previousGui != null) {
            setItem((category.getInventoryHeight() - 1) * 9, ItemStackBuilder.of(designConfig.getBackItemFor(user)).buildConsumer(event -> {
                previousGui.open();

                getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
            }));
        }

        drawProducts(designConfig);
        drawSubCategories();
    }

    private void drawSubCategories() {
        if (category.getSubCategories() == null) {
            return;
        }

        for (ShopCatalogCategory subCategory : category.getSubCategories()) {
            setItem(subCategory.getSlot(), ItemStackBuilder.of(subCategory.buildIcon(user)).buildConsumer(event -> {
                Gui nextGui = new CatalogCategoryGui(getPlayer(), languagePack, this, subCategory);
                nextGui.open();

                getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
            }));
        }
    }

    private void drawProducts(GlobalDesignConfig designConfig) {
        if (products == null) {
            return;
        }

        if (page == 0 && products.size() > 1) {
            setItem(category.getInventoryHeight() * 9 + 8, ItemStackBuilder.of(designConfig.getNextPageItemFor(user)).buildConsumer(event -> {
                page++;
                redraw();

                designConfig.getPageSwitchSound().play(getPlayer());
            }));
        }
        if (page > 0 && page == products.size() - 1) {
            setItem(category.getInventoryHeight() * 9 + 7, ItemStackBuilder.of(designConfig.getPreviousPageItemFor(user)).buildConsumer(event -> {
                page--;
                redraw();

                designConfig.getPageSwitchSound().play(getPlayer());
            }));
        }

        List<Product> products = this.products.get(page);
        needsRedraw = false;
        for (Product product : products) {
            if (product.getPossiblePrices().size() > 1 && !product.bundlePrices()) {
                needsRedraw = true; // TODO: Test, this doesn't make any sense in my head
                break;
            }
        }

        for (int i = 0; i < products.size(); i++) {
            int slot = category.getProductSlots()[i];
            Product product = products.get(i);
            setItem(slot, ItemStackBuilder.of(product.buildIcon(user)).buildItem().build());

            int priceIndex = currencyIndex % product.getPossiblePrices().size();
            CurrencyProduct price = product.getPossiblePrices().get(priceIndex);
            int priceSlot = slot + 9;
            Futures.addCallback(product.canAfford(user, price.getCurrencyKey()), new FutureCallback<>() {
                @Override
                public void onSuccess(Product.AffordResult affordResult) {
                    switch (affordResult.status()) {
                        case SUCCESS -> {
                            setPriceItem(priceSlot, product, price, affordResult.insufficientCurrencies());
                        }
                        case INVALID_CURRENCY -> {
                            setItem(priceSlot, priceIconBuilder(product, price, affordResult.insufficientCurrencies()).buildConsumer(event -> {
                                getPlayer().sendMessage(languagePack.translate(user, "catalog-category-gui-canafford-error"));
                            }));
                        }
                        case COOLDOWN -> {
                            if (affordResult.remainingAmount() > TimeUnit.DAYS.toMillis(365 * 5)) {
                                setItem(priceSlot, ItemStackBuilder.of(Material.BARRIER)
                                    .name(languagePack.translate(user, "product-not-available-name"))
                                    .lore(languagePack.translate(user, "product-not-available-lore").split("\n"))
                                    .buildItem().build());
                            } else {
                                long days = TimeUnit.MILLISECONDS.toDays(affordResult.remainingAmount());
                                long hours = TimeUnit.MICROSECONDS.toHours(affordResult.remainingAmount());
                                String remainingTime;
                                if (days > 0) {
                                    remainingTime = languagePack.translate(user, "product-active-limit-duration-days", days);
                                } else {
                                    remainingTime = languagePack.translate(user, "product-active-limit-duration-hours", hours);
                                }

                                setItem(priceSlot, ItemStackBuilder.of(Material.BARRIER)
                                    .name(languagePack.translate(user, "product-active-limit-name", remainingTime))
                                    .lore(languagePack.translate(user, "product-active-limit-lore", remainingTime).split("\n"))
                                    .buildItem().build());
                            }
                        }
                        case CANT_AFFORD -> {
                            setItem(priceSlot, priceIconBuilder(product, price, affordResult.insufficientCurrencies()).buildConsumer(event -> {
                                if (affordResult.messageKey() != null) {
                                    getPlayer().sendMessage(languagePack.translate(user, "catalog-category-gui-cantafford", languagePack.translate(user, affordResult.messageKey(), affordResult.remainingAmount())));
                                } else {
                                    getPlayer().sendMessage(languagePack.translate(user, "catalog-category-gui-cantafford", affordResult.remainingAmount()));
                                }
                            }));
                        }
                        case NOT_SOLD -> {
                            setItem(priceSlot, ItemStackBuilder.of(Material.BARRIER)
                                .name(languagePack.translate(user, "catalog-category-gui-canafford-notsold"))
                                .buildItem().build());
                        }
                    }
                }

                @Override
                public void onFailure(@NotNull Throwable throwable) {
                    FutureCallback.super.onFailure(throwable);

                    setItem(priceSlot, ItemStackBuilder.of(price.buildIcon(user)).buildConsumer(event -> {
                        getPlayer().sendMessage(languagePack.translate(user, "catalog-category-gui-canafford-error"));
                    }));
                }
            }, HelperExecutors.sync(), 5L, TimeUnit.SECONDS);
        }
    }

    private void setPriceItem(int slot, Product product, CurrencyProduct price, List<String> insufficientCurrencies) {
        setItem(slot, priceIconBuilder(product, price, insufficientCurrencies).buildConsumer(event -> {
            Gui confirmGui = new ConfirmPurchaseGui(getPlayer(), languagePack, CatalogCategoryGui.this, product, price);
            confirmGui.open();

            getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
        }));
    }

    private ItemStackBuilder priceIconBuilder(Product product, CurrencyProduct price, List<String> insufficientCurrencies) {
        ItemStackBuilder iconBuilder;
        List<String> lore = new ArrayList<>(Arrays.asList(languagePack.translate(user, "catalog-category-gui-price-lore-header").split("\n")));

        if (product.bundlePrices()) {
            for (CurrencyProduct possiblePrice : product.getPossiblePrices()) {
                lore.add(possiblePrice.translateShortLore(user, !insufficientCurrencies.contains(possiblePrice.getCurrencyKey())));
            }

            iconBuilder = ItemStackBuilder.of(Material.BUNDLE)
                .transformMeta(itemMeta -> {
                    if (itemMeta instanceof BundleMeta bundleMeta) {
                        for (CurrencyProduct possiblePrice : product.getPossiblePrices()) {
                            bundleMeta.addItem(possiblePrice.buildIcon(user));
                        }
                    }
                    itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                })
                .name(languagePack.translate(user, "product-price-bundle"));
        } else {
            iconBuilder = ItemStackBuilder.of(price.buildIcon(user));
            lore.add(price.translateShortLore(user, !insufficientCurrencies.contains(price.getCurrencyKey())));
        }

        lore.add(languagePack.translate(user, "catalog-category-gui-price-lore-footer"));
        return iconBuilder.clearLore().lore(lore);
    }

    @Override
    public void run() {
        currencyIndex++;
        redraw();
    }
}
