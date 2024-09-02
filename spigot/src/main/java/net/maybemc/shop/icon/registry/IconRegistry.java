package net.maybemc.shop.icon.registry;

import net.maybemc.shop.icon.IconSupplier;

import java.util.Map;

/**
 * @author Nico_ND1
 */
public class IconRegistry {
    private final Map<String, IconSupplier> registry;

    public IconRegistry(Map<String, IconSupplier> registry) {
        this.registry = registry;
    }

    protected IconSupplier getItem(String key) {
        return registry.get(key);
    }
}
