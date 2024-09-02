package net.maybemc.shop.product.luckperms;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.data.DataMutateResult;
import net.luckperms.api.model.data.TemporaryNodeMergeStrategy;
import net.luckperms.api.node.types.PermissionNode;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.Compensatable;
import net.maybemc.shop.product.Product;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Nico_ND1
 */
public class PermissionProduct extends Product implements Compensatable {
    private final ItemStack icon;
    private final Product compensation;

    private final String permission;
    private final long duration;
    private final TimeUnit durationUnit;

    public PermissionProduct(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);
        this.icon = deserializationContext.deserialize(configuration.get("icon"), ItemStack.class);
        this.compensation = deserializeCompensation(configuration, deserializationContext);

        this.permission = configuration.get("permission").getAsString();
        if (configuration.has("duration")) {
            JsonObject durationObject = configuration.getAsJsonObject("duration");
            this.duration = durationObject.get("time").getAsLong();
            this.durationUnit = TimeUnit.valueOf(durationObject.get("unit").getAsString());
        } else {
            this.duration = 0L;
            this.durationUnit = null;
        }
    }

    @Override
    public IconSupplier iconSupplier() {
        return user -> icon;
    }

    @Override
    public String translateName(User viewer) {
        return getLanguagePack().translate(viewer, getLanguageKeyPrefix() + "-name");
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        return getLanguagePack().translate(viewer, getLanguageKeyPrefix() + "-lore").split("\n");
    }

    private String getLanguageKeyPrefix() {
        if (durationUnit == null) {
            return "product-permission-" + permission;
        } else {
            long hours = durationUnit.toHours(duration);
            return "product-permission-" + permission + "-" + hours + "h";
        }
    }

    @Override
    protected CompletableFuture<GiveResult> giveTo_(User user) {
        AtomicReference<GiveResult> resultReference = new AtomicReference<>(errorResult("nothing happened"));
        return LuckPermsProvider.get().getUserManager().modifyUser(user.getUniqueId(), lpUser -> {
            PermissionNode.Builder builder = PermissionNode.builder()
                .permission(this.permission);
            if (durationUnit != null) {
                builder = builder.expiry(duration, durationUnit);
            }
            DataMutateResult.WithMergedNode add = lpUser.data().add(builder.build(), TemporaryNodeMergeStrategy.ADD_NEW_DURATION_TO_EXISTING);
            switch (add.getResult()) {
                case SUCCESS -> {
                    resultReference.set(successResult());
                }
                case FAIL -> {
                    resultReference.set(errorResult());
                }
                case FAIL_ALREADY_HAS -> {
                    resultReference.set(alreadyOwnedResult());
                }
                case FAIL_LACKS -> {
                    resultReference.set(errorResult("DataMutateResult=FAIL_LACKS"));
                }
            }
        }).thenApply(unused -> resultReference.get())
            .exceptionally(throwable -> errorResult(user, throwable, null));
    }

    @Override
    public @Nullable Product getCompensation() {
        return compensation;
    }

    @Override
    public String toString() {
        if (durationUnit != null) {
            return "Permission (" + permission + ") for " + duration + " " + durationUnit.name();
        }
        return "Permission (" + permission + ")";
    }
}
