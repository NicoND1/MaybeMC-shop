package net.maybemc.shop.gui;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import net.maybemc.shop.catalog.ShopCatalog;
import net.maybemc.shop.catalog.ShopCatalogCategory;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * @author Nico_ND1
 */
public class CatalogCategoriesGui extends CommonGui {
    private final ShopCatalog catalog;

    public CatalogCategoriesGui(Player player, LanguagePack languagePack, ShopCatalog catalog) {
        super(player, 5, languagePack, String.format("catalog-%s-categories-gui-title", catalog.name()));
        this.catalog = catalog;
    }

    @Override
    public void redraw() {
        if (isFirstDraw()) {
            GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
            designConfig.drawGlass(this, user, 0, 4);
        }

        if (catalog.getInfoItemSlot() != null) {
            setItem(catalog.getInfoItemSlot(), ItemStackBuilder.of(catalog.getInfoItemType())
                .name(languagePack.translate(getPlayer().getUniqueId(), "catalog-" + catalog.name() + "-categories-gui-info-name"))
                .lore(languagePack.translate(getPlayer().getUniqueId(), "catalog-" + catalog.name() + "-categories-gui-info-lore").split("\n"))
                .buildItem().build());
        }

        for (ShopCatalogCategory category : catalog.categories()) {
            setItem(category.getSlot(), ItemStackBuilder.of(category.buildIcon(user)).buildConsumer(event -> {
                Gui nextGui = new CatalogCategoryGui(getPlayer(), languagePack, this, category);
                nextGui.open();

                getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
            }));
        }
    }
}
