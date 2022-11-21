package net.maybemc.shop.catalog;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@NoArgsConstructor
public class ShopCatalog {
    private String name;
    private List<ShopCatalogCategory> categories;

    public String name() {
        return name;
    }

    public List<ShopCatalogCategory> categories() {
        return categories;
    }

}
