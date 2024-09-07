package net.maybemc.shop.pass;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.common.pass.PassProgress;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.icon.registry.RegistryIconSupplier;
import net.maybemc.shop.product.Product;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class PassExperienceProduct extends Product {
    private final double experience;
    private final IconSupplier iconSupplier;

    public PassExperienceProduct(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);

        this.experience = configuration.get("experience").getAsDouble();

        this.iconSupplier = new RegistryIconSupplier("pass-experience");
    }

    @Override
    protected CompletableFuture<GiveResult> giveTo_(User user) {
        PassRepository passRepository = Meybee.getInstance().getProvider(PassRepository.class);
        UserScope<PassProgress> userScope = user.getUserScope(passRepository.progressScopeKey());
        return userScope.loadValue().thenCompose(passProgress -> {
            passProgress.addExperience(this.experience);
            return userScope.publish(PublisherType.DATABASE).thenApply(unused -> successResult()).exceptionally(throwable -> {
                return errorResult(user, throwable, "experience=" + this.experience);
            });
        }).exceptionally(throwable -> {
            return errorResult(user, throwable, "experience=" + this.experience);
        });
    }

    @Override
    public IconSupplier iconSupplier() {
        return this.iconSupplier;
    }

    @Override
    public String translateName(User viewer) {
        return getLanguagePack().translate(viewer, "product-pass-experience-name", this.experience);
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        return getLanguagePack().translate(viewer, "product-pass-experience-lore", this.experience).split("\n");
    }
}
