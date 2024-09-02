package net.maybemc.shop.product;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.maybemc.meybee.api.json.MeybeeGson;
import net.maybemc.shop.product.factory.ProductFactory;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.List;

/**
 * @author Nico_ND1
 */
public class GsonProduct extends MeybeeGson<Product> {
    private final List<ProductFactory> productFactories;

    public GsonProduct(List<ProductFactory> productFactories) {
        this.productFactories = productFactories;
    }

    @Override
    public void serialize(Product product, JsonObject jsonObject, Type type, JsonSerializationContext jsonSerializationContext) {
        throw new UnsupportedOperationException();
    }

    @Override
    public @Nullable Product deserialize(JsonObject jsonObject, Type type1, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        String type = jsonObject.get("type").getAsString();
        for (ProductFactory productFactory : productFactories) {
            if (productFactory.getType().equals(type)) {
                return productFactory.create(jsonObject, jsonDeserializationContext);
            }
        }
        throw new JsonParseException("no product factory found for type " + type);
    }
}
