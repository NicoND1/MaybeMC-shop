package net.maybemc.shop.icon;

import net.maybemc.meybee.api.user.User;
import org.bukkit.inventory.ItemStack;

/**
 * @author Nico_ND1
 */
public interface IconSupplier {
    ItemStack supplyIcon(User user);
}
