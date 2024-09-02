package net.maybemc.shop.product.factory;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.shop.product.Product;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * @author Nico_ND1
 */
public class ReflectionProductFactory extends ProductFactory {
    private final String type;
    private final String className;

    public ReflectionProductFactory(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);
        this.type = configuration.get("type").getAsString();
        this.className = configuration.get("class").getAsString();
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public Product create(JsonObject configuration, JsonDeserializationContext deserializationContext) throws RuntimeException {
        try {
            Class<? extends Product> clazz = (Class<? extends Product>) Class.forName(className);

            Constructor<? extends Product> constructor = clazz.getConstructor(JsonObject.class, JsonDeserializationContext.class);
            return constructor.newInstance(configuration, deserializationContext);
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException | IllegalAccessException |
                 ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
