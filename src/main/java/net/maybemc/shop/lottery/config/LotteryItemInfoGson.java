package net.maybemc.shop.lottery.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.maybemc.shop.lottery.item.CosmeticLotteryItem;
import net.maybemc.shop.lottery.item.CurrencyLotteryItem;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.shop.lottery.item.PermissionLotteryItem;
import net.maybemc.shop.lottery.item.ProductLotteryItem;
import net.maybemc.shop.lottery.item.RankLotteryItem;
import net.maybemc.shop.lottery.item.bundle.LotteryItemBundle;
import net.maybemc.shop.lottery.item.list.CosmeticLotteryItemList;
import net.maybemc.shop.lottery.item.list.CurrencyLotteryItemList;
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
public class LotteryItemInfoGson extends MeybeeGson<LotteryItemInfo> {
    private final Map<String, Class<? extends LotteryItemInfo>> classMapping = new HashMap<>();

    public LotteryItemInfoGson() {
        classMapping.put("cosmetic", CosmeticLotteryItem.class);
        classMapping.put("currency", CurrencyLotteryItem.class);
        classMapping.put("permission", PermissionLotteryItem.class);
        classMapping.put("rank", RankLotteryItem.class);

        classMapping.put("cosmetic-list", CosmeticLotteryItemList.class);
        classMapping.put("currency-list", CurrencyLotteryItemList.class);

        classMapping.put("bundle", LotteryItemBundle.class);

        classMapping.put("product", ProductLotteryItem.class);
    }

    @Override
    public void serialize(LotteryItemInfo lotteryItemInfo, JsonObject jsonObject, Type type, JsonSerializationContext jsonSerializationContext) {
    }

    @Override
    public @Nullable LotteryItemInfo deserialize(JsonObject jsonObject, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        try {
            Class<? extends LotteryItemInfo> clazz;
            if (jsonObject.has("class")) {
                clazz = (Class<? extends LotteryItemInfo>) Class.forName(jsonObject.get("class").getAsString());
            } else {
                clazz = classMapping.get(jsonObject.get("type").getAsString());
            }
            Constructor<? extends LotteryItemInfo> constructor = clazz.getConstructor(JsonObject.class, JsonDeserializationContext.class);
            return constructor.newInstance(jsonObject, jsonDeserializationContext);
        } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException | InstantiationException |
                 IllegalAccessException e) {
            throw new JsonParseException("Error deserializing lottery item", e);
        }
    }
}
