package net.maybemc.shop.greeting;

import com.google.gson.Gson;
import lombok.Data;
import lombok.Getter;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.json.DefaultConfig;
import net.maybemc.meybee.api.json.GsonCreator;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.shop.config.GsonIconSupplier;
import net.maybemc.shop.config.ShopConfig;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.GsonProduct;
import net.maybemc.shop.product.Product;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/greetings")
public class GreetingConfig implements DefaultConfig, GsonCreator {
    private List<Greeting> greetings;
    private long loadDelay;

    @Override
    public void setDefaultValues() {
        greetings = new ArrayList<>();
        loadDelay = 30L;
    }

    public List<Greeting> getGreetings() {
        return greetings.stream().filter(greeting -> !greeting.isDisabled()).toList();
    }

    public long getLoadDelay() {
        return loadDelay;
    }

    @Override
    public @NotNull Gson createGson(@NotNull GsonProvider gsonProvider) {
        ShopConfig shopConfig = Meybee.getInstance().getProvider(ShopConfig.class);
        return gsonProvider.createBuilder()
            .registerTypeAdapter(Product.class, new GsonProduct(shopConfig.getProductFactories()))
            .registerTypeAdapter(IconSupplier.class, new GsonIconSupplier())
            .create();
    }

    @Data
    public static class Greeting {
        private boolean disabled;
        private String key;
        private List<Product> gifts;
        private Sound sound;
        private boolean sendMessageHeader;
        private boolean sendMessageForGifts;
        private boolean summarizeGiftsToAmount;
        private boolean universalMessage;
    }
}
