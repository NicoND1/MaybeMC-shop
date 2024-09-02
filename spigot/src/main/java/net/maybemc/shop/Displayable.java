package net.maybemc.shop;

import me.lucko.helper.item.ItemStackBuilder;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.icon.IconSupplier;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

/**
 * @author Nico_ND1
 */
public interface Displayable {
    IconSupplier iconSupplier();

    String translateName(User viewer);

    @Nullable
    String[] translateLore(User viewer);

    default ItemStackBuilder iconBuilder(User viewer) {
        return ItemStackBuilder.of(iconSupplier().supplyIcon(viewer))
            .hideAttributes()
            .name(translateName(viewer))
            .lore(translateLore(viewer));
    }

    default ItemStack buildIcon(User viewer) {
        return iconBuilder(viewer).build();
    }

    default LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }
}
