package net.maybemc.shop.lottery.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.lottery.item.CurrencyConsolationPrice;
import net.maybemc.meybee.api.json.MeybeeGson;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Nico_ND1
 */
public class ConsolationPriceGson extends MeybeeGson<ConsolationPrice> {
    private final Map<String, Class<? extends ConsolationPrice>> classMapping = new HashMap<>();

    public ConsolationPriceGson() {
        classMapping.put("currency", CurrencyConsolationPrice.class);
    }

    @Override
    public void serialize(ConsolationPrice consolationPrice, JsonObject jsonObject, Type type, JsonSerializationContext jsonSerializationContext) {
    }

    @Override
    public @Nullable ConsolationPrice deserialize(JsonObject jsonObject, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        try {
            Class<? extends ConsolationPrice> clazz;
            if (jsonObject.has("class")) {
                clazz = (Class<? extends ConsolationPrice>) Class.forName(jsonObject.get("class").getAsString());
            } else {
                clazz = classMapping.get(jsonObject.get("type").getAsString());
            }
            Constructor<? extends ConsolationPrice> constructor = clazz.getConstructor(JsonObject.class, JsonDeserializationContext.class);
            return constructor.newInstance(jsonObject, jsonDeserializationContext);
        } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new JsonParseException("Error deserializing lottery item for class " + jsonObject.get("class").getAsString(), e);
        }
    }
}
