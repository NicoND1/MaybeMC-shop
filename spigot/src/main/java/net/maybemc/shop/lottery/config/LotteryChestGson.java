package net.maybemc.shop.lottery.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.meybee.api.json.MeybeeGson;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Nico_ND1
 */
public class LotteryChestGson extends MeybeeGson<LotteryChest> {
    @Override
    public void serialize(LotteryChest lotteryChest, JsonObject jsonObject, Type type, JsonSerializationContext jsonSerializationContext) {
    }

    @Override
    public @Nullable LotteryChest deserialize(JsonObject jsonObject, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        String id = jsonObject.get("id").getAsString();
        ItemStack icon;
        if (jsonObject.has("icon")) {
            icon = jsonDeserializationContext.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else {
            icon = new ItemStack(Material.valueOf(jsonObject.get("iconType").getAsString()));
        }
        int inventorySlot = jsonObject.get("inventorySlot").getAsInt();
        List<LotteryItemInfo> items = new ArrayList<>();
        for (JsonElement element : jsonObject.getAsJsonArray("items")) {
            items.add(jsonDeserializationContext.deserialize(element, LotteryItemInfo.class));
        }

        String currencyKey = "lottery-chest-";
        if (jsonObject.has("currencyKey")) {
            currencyKey = jsonObject.get("currencyKey").getAsString();
        }
        return new LotteryChest(id, icon, inventorySlot, items, currencyKey);
    }
}
