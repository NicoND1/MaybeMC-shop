package net.maybemc.shop.headhunt;

import lombok.Data;
import org.bukkit.inventory.ItemStack;

/**
 * @author Nico_ND1
 */
@Data
public class HeadhuntComponent {
    private String name;
    private int slot;
    private ItemStack icon;
}
