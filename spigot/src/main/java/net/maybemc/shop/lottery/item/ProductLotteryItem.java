package net.maybemc.shop.lottery.item;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.shop.product.Compensatable;
import net.maybemc.shop.product.Product;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class ProductLotteryItem implements LotteryItem {
    private final Product product;
    private final double probability;
    private final CosmeticRarity rarity;
    private final WinAnimation winAnimation;

    public ProductLotteryItem(JsonObject jsonObject, JsonDeserializationContext context) {
        this.product = context.deserialize(jsonObject.get("product"), Product.class);
        this.probability = jsonObject.get("probability").getAsDouble();
        this.rarity = CosmeticRarity.valueOf(jsonObject.get("rarity").getAsString());
        if (jsonObject.has("winAnimation")) {
            this.winAnimation = WinAnimation.valueOf(jsonObject.get("winAnimation").getAsString());
        } else {
            this.winAnimation = WinAnimation.NONE;
        }
    }

    @Override
    public CompletableFuture<GiveResult> give(User target) {
        return product.giveTo(target).thenApply(giveResult -> {
            return switch (giveResult.status()) {
                case SUCCESS -> GiveResult.SUCCESS;
                case ALREADY_OWNED ->
                    throw new IllegalStateException("Give result of " + product + " is ALREAD_OWNED, which is illegal in the lottery");
                case COMPENSATED -> GiveResult.DOUBLED;
                case ERROR -> GiveResult.ERROR;
            };
        });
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
        return product.iconSupplier().supplyIcon(target);
    }

    @Override
    public String translateName(UUID target) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(target);
        return product.translateName(user);
    }

    @Override
    public String[] translateLore(UUID target) {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(target);
        return product.translateLore(user);
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        if (product instanceof Compensatable compensatable) {
            Product compensation = compensatable.getCompensation();
            if (compensation != null) {
                return new ProductConsolationPrice(compensatable.getCompensation());
            } else {
                ShopPlugin.LOGGER.warning("Product is Compensatable but returns null compensation: " + product);
            }
        }
        return null;
    }
}
