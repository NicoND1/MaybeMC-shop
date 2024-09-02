package net.maybemc.shop.icon.registry;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.icon.IconSupplier;
import org.bukkit.inventory.ItemStack;

/**
 * @author Nico_ND1
 */
public class RegistryIconSupplier implements IconSupplier {
    private final String key;

    public RegistryIconSupplier(String key) {
        this.key = key;
    }

    @Override
    public ItemStack supplyIcon(User user) {
        IconRegistry iconRegistry = Meybee.getInstance().getProvider(IconRegistry.class);
        IconSupplier item = iconRegistry.getItem(key);
        if (item == null) {
            throw new NullPointerException("Icon from registry not found: " + key);
        }
        return item.supplyIcon(user);
    }
}
