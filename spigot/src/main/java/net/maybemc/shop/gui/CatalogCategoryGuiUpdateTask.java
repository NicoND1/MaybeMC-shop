package net.maybemc.shop.gui;

import me.lucko.helper.menu.Gui;
import me.lucko.helper.metadata.Metadata;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * @author Nico_ND1
 */
public class CatalogCategoryGuiUpdateTask implements Runnable {
    @Override
    public void run() {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Metadata.provideForPlayer(onlinePlayer.getUniqueId()).get(Gui.OPEN_GUI_KEY).ifPresent(gui -> {
                if (gui instanceof CatalogCategoryGui) {
                    ((CatalogCategoryGui) gui).run();
                }
            });
        }
    }
}
