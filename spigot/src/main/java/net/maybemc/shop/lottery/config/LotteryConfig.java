package net.maybemc.shop.lottery.config;

import com.google.gson.Gson;
import lombok.Getter;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.item.LotteryItemInfo;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.json.GsonCreator;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.meybee.spigot.warp.Warp;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * @author Nico_ND1
 */
@Getter
@Config(filePath = "*/lottery.json")
public class LotteryConfig implements GsonCreator {
    private Warp chestWarp;
    private int animationItemAmount;
    private List<LotteryChest> chests;

    @Override
    public @NotNull Gson createGson(@NotNull GsonProvider gsonProvider) {
        return gsonProvider.createBuilder()
            .registerTypeAdapter(LotteryChest.class, new LotteryChestGson())
            .registerTypeAdapter(LotteryItemInfo.class, new LotteryItemInfoGson())
            .registerTypeAdapter(ConsolationPrice.class, new ConsolationPriceGson())
            .create();
    }

    public LotteryChest getChest(String id) {
        return chests.stream()
            .filter(lotteryChest -> lotteryChest.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new NullPointerException(id));
    }
}
