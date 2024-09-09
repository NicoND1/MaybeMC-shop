package net.maybemc.shop.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.maybemc.meybee.api.json.MeybeeGson;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.icon.registry.IconRegistry;
import net.maybemc.shop.pass.PassNPCConfig;
import net.maybemc.shop.product.factory.ProductFactory;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Nico_ND1
 */
public class GsonShopConfig extends MeybeeGson<ShopConfig> {
    @Override
    public void serialize(ShopConfig shopConfig, JsonObject jsonObject, Type type, JsonSerializationContext jsonSerializationContext) {
    }

    @Override
    public @Nullable ShopConfig deserialize(JsonObject jsonObject, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        String languagePackName = jsonObject.get("languagePackName").getAsString();

        Map<String, IconSupplier> iconRegistryMap = new HashMap<>();
        JsonObject iconRegistryObject = jsonObject.getAsJsonObject("iconRegistry");
        for (String key : iconRegistryObject.keySet()) {
            iconRegistryMap.put(key, jsonDeserializationContext.deserialize(iconRegistryObject.getAsJsonObject(key), IconSupplier.class));
        }

        List<ProductFactory> productFactories = new ArrayList<>();
        for (JsonElement element : jsonObject.getAsJsonArray("productFactories")) {
            JsonObject factoryObject = element.getAsJsonObject();
            String factoryClassName = factoryObject.get("factoryClass").getAsString();
            Class<? extends ProductFactory> factoryClass;
            try {
                factoryClass = (Class<? extends ProductFactory>) Class.forName(factoryClassName);
            } catch (ClassNotFoundException e) {
                throw new JsonParseException("Couldn't find product factory class for " + factoryClassName, e);
            }

            try {
                Constructor<? extends ProductFactory> constructor = factoryClass.getConstructor(JsonObject.class, JsonDeserializationContext.class);
                ProductFactory productFactory = constructor.newInstance(factoryObject, jsonDeserializationContext);
                productFactories.add(productFactory);
            } catch (NoSuchMethodException | InvocationTargetException | InstantiationException |
                     IllegalAccessException e) {
                throw new JsonParseException("Couldn't create product factory for " + factoryClassName, e);
            }
        }

        boolean enableLottery = false;
        if (jsonObject.has("enableLottery")) {
            enableLottery = jsonObject.get("enableLottery").getAsBoolean();
        }

        boolean enableGreetings = false;
        if (jsonObject.has("enableGreetings")) {
            enableGreetings = jsonObject.get("enableGreetings").getAsBoolean();
        }

        boolean enableHeadhunt = false;
        if (jsonObject.has("enableHeadhunt")) {
            enableHeadhunt = jsonObject.get("enableHeadhunt").getAsBoolean();
        }

        String passApiEndpint = "http://localhost:8084";
        if (jsonObject.has("passApiEndpoint")) {
            passApiEndpint = jsonObject.get("passApiEndpoint").getAsString();
        }

        PassNPCConfig passNPC = null;
        if (jsonObject.has("passNPC")) {
            passNPC = jsonDeserializationContext.deserialize(jsonObject.getAsJsonObject("passNPC"), PassNPCConfig.class);
        }

        return new ShopConfig(languagePackName, new IconRegistry(iconRegistryMap), productFactories, enableLottery, enableGreetings, enableHeadhunt, passApiEndpint, passNPC);
    }
}
