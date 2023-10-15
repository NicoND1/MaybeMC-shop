package net.maybemc.shop.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.icon.registry.RegistryIconSupplier;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;

/**
 * @author Nico_ND1
 */
public class GsonIconSupplier implements JsonDeserializer<IconSupplier> {
    @Override
    public IconSupplier deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (json.isJsonPrimitive()) {
            return user -> new ItemStack(Material.valueOf(json.getAsString()));
        } else {
            JsonObject jsonObject = json.getAsJsonObject();
            if (jsonObject.has("icon")) {
                return user -> context.deserialize(jsonObject.get("icon"), ItemStack.class);
            } else if (jsonObject.has("registryKey")) {
                return new RegistryIconSupplier(jsonObject.get("registryKey").getAsString());
            } else if (jsonObject.has("type")) {
                return user -> new ItemStack(Material.valueOf(jsonObject.get("type").getAsString()));
            }
        }
        throw new JsonParseException("unknown icon supplier " + json);
    }
}
