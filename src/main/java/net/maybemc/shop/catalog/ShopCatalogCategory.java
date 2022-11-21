package net.maybemc.shop.catalog;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.Displayable;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.Product;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ShopCatalogCategory implements Displayable {
    private String catalogName;
    private String name;
    private int slot;
    private IconSupplier iconSupplier;
    private List<Product> products;
    private int[] productSlots;

    public List<Product> getProducts() {
        return products;
    }

    @Override
    public IconSupplier iconSupplier() {
        return iconSupplier;
    }

    public int[] getProductSlots() {
        return productSlots;
    }

    @Override
    public String translateName(User viewer) {
        return getLanguagePack().translate(viewer, "catalog-" + catalogName + "-category-" + name + "-name");
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        return getLanguagePack().translate(viewer, "catalog-" + catalogName + "-category-" + name + "-lore").split("\n");
    }
}
