package net.maybemc.shop.lottery.item;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.product.Product;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
public class ProductConsolationPrice implements ConsolationPrice {
    private final Product compensation;

    public ProductConsolationPrice(Product compensation) {
        this.compensation = compensation;
    }

    @Override
    public ItemStack getIcon() {
        return compensation.iconSupplier().supplyIcon(null);
    }

    @Override
    public String translateName(UUID target) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(target);
        return compensation.translateName(user);
    }

    @Override
    public String[] translateLore(UUID target) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(target);
        return compensation.translateLore(user);
    }

    @Override
    public void giveTo(User user) {
        // We don't call giveTo here, because a Product is automatically compensated
        //compensation.giveTo(user);
    }
}
