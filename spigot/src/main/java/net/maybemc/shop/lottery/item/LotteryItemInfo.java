package net.maybemc.shop.lottery.item;

import me.lucko.helper.item.ItemStackBuilder;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.lottery.ConsolationPrice;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
public interface LotteryItemInfo {
    double getProbability();

    CosmeticRarity getRarity();

    ItemStack getIcon(User target);

    default ItemStack buildIcon(User target) {
        ItemStackBuilder itemStackBuilder = ItemStackBuilder.of(getIcon(target));
        String[] lore = translateRequiredLore(target.getUniqueId());
        if (lore == null) {
            return itemStackBuilder
                .name(translateName(target.getUniqueId()))
                .flag(ItemFlag.values())
                .build();
        }

        String[] newLore = new String[lore.length];
        System.arraycopy(lore, 0, newLore, 0, lore.length);
        return itemStackBuilder
            .name(translateName(target.getUniqueId()))
            .lore(newLore)
            .flag(ItemFlag.values())
            .build();
    }

    String translateName(UUID target);

    String[] translateLore(UUID target);

    default @Nullable String[] translateRequiredLore(UUID target) {
        return null;
    }

    LotteryItem.WinAnimation getWinAnimation();

    @Nullable
    ConsolationPrice getConsolationPrice();

    public enum WinAnimation {
        NONE,
        FIREWORK,
        BROADCAST_MESSAGE
    }

    public enum GiveResult {
        SUCCESS,
        DOUBLED,
        ERROR
    }
}
