package net.maybemc.shop.lottery.item;

import com.google.common.base.Objects;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.data.DataMutateResult;
import net.luckperms.api.model.data.TemporaryNodeMergeStrategy;
import net.luckperms.api.node.types.PermissionNode;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.lottery.ConsolationPrice;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author Nico_ND1
 */
public class PermissionLotteryItem implements LotteryItem {
    private final double probability;
    private final CosmeticRarity rarity;
    private final ItemStack icon;
    private final WinAnimation winAnimation;
    private ConsolationPrice consolationPrice;

    private final String permission;
    private long duration;
    private TimeUnit durationUnit;

    public PermissionLotteryItem(JsonObject jsonObject, JsonDeserializationContext context) {
        this.probability = jsonObject.get("probability").getAsDouble();
        this.rarity = CosmeticRarity.valueOf(jsonObject.get("rarity").getAsString());
        if (jsonObject.has("icon")) {
            this.icon = context.deserialize(jsonObject.get("icon"), ItemStack.class);
        } else {
            this.icon = new ItemStack(Material.valueOf(jsonObject.get("iconType").getAsString()));
        }
        if (jsonObject.has("winAnimation")) {
            this.winAnimation = WinAnimation.valueOf(jsonObject.get("winAnimation").getAsString());
        } else {
            this.winAnimation = WinAnimation.NONE;
        }
        this.permission = jsonObject.getAsJsonObject("permission").get("name").getAsString();
        if (jsonObject.getAsJsonObject("permission").has("duration")) {
            this.duration = jsonObject.getAsJsonObject("permission").get("duration").getAsLong();
            this.durationUnit = TimeUnit.valueOf(jsonObject.getAsJsonObject("permission").get("durationUnit").getAsString());
        }

        if (jsonObject.has("consolationPrice")) {
            this.consolationPrice = context.deserialize(jsonObject.get("consolationPrice"), ConsolationPrice.class);
        }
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
        return getLanguagePack().translate(target, getLanguageKeyPrefix() + "-name");
    }

    @Override
    public String[] translateLore(UUID target) {
        return getLanguagePack().translate(target, getLanguageKeyPrefix() + "-lore").split("\n");
    }

    private String getLanguageKeyPrefix() {
        if (durationUnit == null) {
            return "lottery-win-permission-" + permission;
        } else {
            long hours = durationUnit.toHours(duration);
            return "lottery-win-permission-" + permission + "-" + hours + "-h";
        }
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public CompletableFuture<GiveResult> give(User target) {
        AtomicReference<GiveResult> result = new AtomicReference<>(GiveResult.ERROR);
        return LuckPermsProvider.get().getUserManager().modifyUser(target.getUniqueId(), user -> {
                PermissionNode.Builder builder = PermissionNode.builder()
                    .permission(this.permission);
                if (durationUnit != null) {
                    builder = builder.expiry(duration, durationUnit);
                }

                DataMutateResult.WithMergedNode add = user.data().add(builder.build(), TemporaryNodeMergeStrategy.ADD_NEW_DURATION_TO_EXISTING);
                switch (add.getResult()) {
                    case SUCCESS -> {
                        result.set(GiveResult.SUCCESS);
                    }
                    case FAIL, FAIL_LACKS -> {
                        result.set(GiveResult.ERROR);
                    }
                    case FAIL_ALREADY_HAS -> {
                        result.set(GiveResult.DOUBLED);
                    }
                }
            }).thenApply(unused -> result.get())
            .exceptionally(throwable -> {
                throwable.printStackTrace();
                return result.get();
            });
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return consolationPrice;
    }

    private LanguagePack getLanguagePack() {
        return JavaPlugin.getPlugin(ShopPlugin.class).getLanguagePack();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PermissionLotteryItem that = (PermissionLotteryItem) o;
        return duration == that.duration && Objects.equal(permission, that.permission) && durationUnit == that.durationUnit;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(permission, duration, durationUnit);
    }
}
