package net.maybemc.shop.product.factory;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.shop.product.Product;

/**
 * @author Nico_ND1
 */
public abstract class ProductFactory {
    public ProductFactory(JsonObject configuration, JsonDeserializationContext deserializationContext) {
    }

    public abstract String getType();

    public abstract Product create(JsonObject configuration, JsonDeserializationContext deserializationContext) throws RuntimeException;
}
