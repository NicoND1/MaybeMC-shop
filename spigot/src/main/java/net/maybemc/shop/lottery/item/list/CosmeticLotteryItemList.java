package net.maybemc.shop.lottery.item.list;

import com.google.common.base.MoreObjects;
import com.google.common.base.Objects;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.cosmetics.Cosmetic;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.cosmetics.CosmeticRepository;
import net.maybemc.cosmetics.price.NonePrice;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.lottery.item.CosmeticLotteryItem;
import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.shop.lottery.item.UnavailableLotteryItem;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.i18n.LanguageRepository;
import net.maybemc.meybee.api.user.User;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author Nico_ND1
 */
public class CosmeticLotteryItemList implements LotteryItemList {
    private final String[] categories;
    private final String localeKeyPrefix;
    private final CosmeticRarity rarity;
    private final double probability;
    private final ItemStack icon;
    private final WinAnimation winAnimation;
    private final ConsolationPrice consolationPrice;

    private final LanguagePack cosmeticsLanguagePack;
    private final List<Cosmetic> cosmetics;

    public CosmeticLotteryItemList(JsonObject jsonObject, JsonDeserializationContext context) {
        if (jsonObject.has("category")) {
            this.categories = new String[] {jsonObject.get("category").getAsString()};
        } else {
            JsonArray categoriesArray = jsonObject.getAsJsonArray("categories");
            this.categories = new String[categoriesArray.size()];
            for (int i = 0; i < categoriesArray.size(); i++) {
                this.categories[i] = categoriesArray.get(i).getAsString();
            }
        }
        this.localeKeyPrefix = jsonObject.get("localeKeyPrefix").getAsString();
        this.rarity = CosmeticRarity.valueOf(jsonObject.get("rarity").getAsString());
        this.probability = jsonObject.get("probability").getAsDouble();
        if (jsonObject.has("icon")) {
            this.icon = context.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else {
            this.icon = new ItemStack(Material.valueOf(jsonObject.get("iconType").getAsString()));
        }
        if (jsonObject.has("winAnimation")) {
            this.winAnimation = LotteryItem.WinAnimation.valueOf(jsonObject.get("winAnimation").getAsString());
        } else {
            this.winAnimation = LotteryItem.WinAnimation.NONE;
        }
        this.consolationPrice = context.deserialize(jsonObject.get("consolationPrice"), ConsolationPrice.class);

        this.cosmeticsLanguagePack = Meybee.getInstance().getProvider(LanguageRepository.class).loadPack("cosmetics");
        this.cosmetics = new ArrayList<>();
        readCosmetics();
    }

    private void readCosmetics() {
        CosmeticRepository cosmeticRepository = Meybee.getInstance().getProvider(CosmeticRepository.class);
        cosmetics.addAll(cosmeticRepository.findCosmetics(categories).stream()
            .filter(cosmetic -> cosmetic.getRarity() == rarity)
            .filter(cosmetic -> !(cosmetic.getPrice() instanceof NonePrice))
            .collect(Collectors.toList()));
    }

    @Override
    public double getProbability() {
        return probability;
    }

    @Override
    public CosmeticRarity getRarity() {
        return rarity;
    }

    @Override
    public ItemStack getIcon(User target) {
        return icon;
    }

    @Override
    public String translateName(UUID target) {
        return getLanguagePack().translate(target, localeKeyPrefix + "-name");
    }

    @Override
    public String[] translateLore(UUID target) {
        return getLanguagePack().translate(target, localeKeyPrefix + "-lore").split("\n");
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return consolationPrice;
    }

    @Override
    public LotteryItem getRandomItem() {
        if (cosmetics.isEmpty()) {
            return new UnavailableLotteryItem(this);
        } else {
            Cosmetic cosmetic = cosmetics.get(RandomUtils.nextInt(0, cosmetics.size()));
            return new CosmeticLotteryItem(cosmetic, probability, winAnimation, consolationPrice, cosmeticsLanguagePack);
        }
    }

    private LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CosmeticLotteryItemList that = (CosmeticLotteryItemList) o;
        return Objects.equal(categories, that.categories);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode((Object) categories);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("categories", categories)
            .toString();
    }
}
