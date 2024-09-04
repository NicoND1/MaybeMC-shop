package net.maybemc.shop.rest;

import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.json.DefaultConfig;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/shop.json")
public class ShopConfig implements DefaultConfig {
    @Override
    public void setDefaultValues() {

    }
}
