package net.maybemc.shop.lottery;

import net.maybemc.meybee.api.user.User;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
public interface ConsolationPrice {
    ItemStack getIcon();

    String translateName(UUID target);

    String[] translateLore(UUID target);

    void giveTo(User user);
}
