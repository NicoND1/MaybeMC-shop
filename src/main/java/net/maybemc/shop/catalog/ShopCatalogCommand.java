package net.maybemc.shop.catalog;

import me.lucko.helper.menu.Gui;
import me.lucko.helper.metadata.Metadata;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.shop.config.ShopCatalogsConfig;
import net.maybemc.shop.gui.CatalogCategoriesGui;
import net.maybemc.shop.gui.CatalogCategoryGui;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @author Nico_ND1
 */
public class ShopCatalogCommand implements CommandExecutor {
    private final LanguagePack languagePack;
    private final ShopCatalogsConfig config;

    public ShopCatalogCommand(LanguagePack languagePack, ShopCatalogsConfig config) {
        this.languagePack = languagePack;
        this.config = config;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Player player = (Player) commandSender;

        if (args.length == 1 || args.length == 2) {
            for (ShopCatalog catalog : config.getCatalogs()) {
                if (catalog.name().equals(args[0])) {
                    if (args.length == 2) {
                        for (ShopCatalogCategory category : catalog.categories()) {
                            if (category.getName().equals(args[1])) {
                                Gui gui = new CatalogCategoryGui(player, languagePack, getOpenGui(player), category);
                                gui.open();
                                return true;
                            }
                        }
                        return true;
                    }
                    Gui gui = new CatalogCategoriesGui((Player) commandSender, languagePack, catalog);
                    gui.open();
                    return true;
                }
            }

            player.sendMessage(languagePack.translate(player.getUniqueId(), "catalog-command-catalog-not-found"));
        }
        return true;
    }

    // TODO: implement into helper, to detect previous opened inventory and set back item automatically
    private Gui getOpenGui(Player player) {
        return Metadata.provideForPlayer(player).getOrNull(Gui.OPEN_GUI_KEY);
    }
}
