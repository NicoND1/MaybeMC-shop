package net.maybemc.shop.catalog;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.spigot.warp.Warp;

import java.util.List;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@NoArgsConstructor
public class ShopCatalog {
    private String name;
    private List<ShopCatalogCategory> categories;
    private Warp villagerSpawn;

    public String name() {
        return name;
    }

    public List<ShopCatalogCategory> categories() {
        return categories;
    }

    public Warp getVillagerSpawn() {
        return villagerSpawn;
    }
}
