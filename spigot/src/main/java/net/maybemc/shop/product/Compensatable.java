package net.maybemc.shop.product;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.meybee.api.user.User;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public interface Compensatable {
    @Nullable
    Product getCompensation();

    default CompletableFuture<Product.GiveResult> giveCompensationTo(User user) {
        Product compensation = getCompensation();
        if (compensation == null) {
            return CompletableFuture.completedFuture(new Product.GiveResult(Product.GiveResultStatus.ALREADY_OWNED, null, null));
        } else {
            return compensation.giveTo(user).thenApply(giveResult -> {
                if (giveResult.isSuccess()) {
                    return compensation.compensatedResult(compensation);
                } else if (giveResult.alreadyOwned()) {
                    return compensation.errorResult(
                        user,
                        new IllegalStateException("product compensation returned with 'ALREADY_OWNED', but shouldn't happen"),
                        getClass().getName() + "+" + compensation.getClass().getName()
                    );
                }
                return giveResult;
            });
        }
    }

    @Nullable
    default Product deserializeCompensation(JsonObject jsonObject, JsonDeserializationContext context) {
        if (jsonObject.has("compensation")) {
            return context.deserialize(jsonObject.get("compensation"), Product.class);
        }
        return null;
    }
}
