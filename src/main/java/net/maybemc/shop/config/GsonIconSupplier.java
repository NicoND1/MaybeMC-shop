package net.maybemc.shop.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.maybemc.meybee.api.json.MeybeeGson;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.icon.registry.RegistryIconSupplier;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;

/**
 * @author Nico_ND1
 */
public class GsonIconSupplier extends MeybeeGson<IconSupplier> {
    @Override
    public void serialize(IconSupplier iconSupplier, JsonObject jsonObject, Type type, JsonSerializationContext jsonSerializationContext) {
    }

    @Override
    public @Nullable IconSupplier deserialize(JsonObject jsonObject, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        if (jsonObject.isJsonPrimitive()) {
            return user -> new ItemStack(Material.valueOf(jsonObject.getAsString()));
        } else if (jsonObject.has("icon")) {
            return user -> jsonDeserializationContext.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else if (jsonObject.has("registryKey")) {
            return new RegistryIconSupplier(jsonObject.get("registryKey").getAsString());
        } else if (jsonObject.has("type")) {
            return user -> new ItemStack(Material.valueOf(jsonObject.get("type").getAsString()));
        }
        throw new JsonParseException("unknown icon supplier " + jsonObject);
    }
}
