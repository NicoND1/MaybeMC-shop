package net.maybemc.shop.headhunt;

import com.google.gson.Gson;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.json.GsonCreator;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.config.GsonIconSupplier;
import net.maybemc.shop.config.ShopConfig;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.GsonProduct;
import net.maybemc.shop.product.Product;
import org.apache.commons.lang.math.RandomUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author Nico_ND1
 */
@Config(filePath = "/home/meybee/headhunt.json")
public class HeadhuntGlobalConfig implements GsonCreator {
    private List<HeadhuntComponent> components;
    private List<Product> headRewardPool;
    private List<Headhunt> headhunts;

    @Override
    public @NotNull Gson createGson(@NotNull GsonProvider gsonProvider) {
        ShopConfig shopConfig = Meybee.getInstance().getProvider(ShopConfig.class);
        return gsonProvider.createBuilder()
            .setDateFormat("dd.MM.yyyy HH:mm")
            .registerTypeAdapter(Product.class, new GsonProduct(shopConfig.getProductFactories()))
            .registerTypeAdapter(IconSupplier.class, new GsonIconSupplier())
            .create();
    }

    public List<HeadhuntComponent> getComponents() {
        return components;
    }

    public Product getHeadReward() {
        return headRewardPool.get(RandomUtils.nextInt(headRewardPool.size()));
    }

    public Optional<Headhunt> getActiveHeadhunt() {
        return headhunts.stream().filter(Headhunt::isActive).findFirst();
    }
}
