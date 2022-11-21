package net.maybemc.shop.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.shop.catalog.ShopCatalog;

import java.util.List;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/shop-catalogs")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ShopCatalogsConfig {
    private List<ShopCatalog> catalogs;
}
