package net.maybemc.shop.product.cosmetic;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.maybemc.cosmetics.Cosmetic;
import net.maybemc.cosmetics.CosmeticRepository;
import net.maybemc.cosmetics.context.CosmeticContext;
import net.maybemc.cosmetics.price.Purchase;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.i18n.LanguageRepository;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.icon.IconSupplier;
import net.maybemc.shop.product.Compensatable;
import net.maybemc.shop.product.Ownable;
import net.maybemc.shop.product.Product;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

/**
 * @author Nico_ND1
 */
public class CosmeticProduct extends Product implements Ownable, Compensatable {
    private final Cosmetic cosmetic;
    private final LanguagePack languagePack;

    private final Product compensation;

    public CosmeticProduct(JsonObject configuration, JsonDeserializationContext deserializationContext) {
        super(configuration, deserializationContext);

        String cosmeticId = configuration.get("cosmeticId").getAsString();
        CosmeticRepository cosmeticRepository = Meybee.getInstance().getProvider(CosmeticRepository.class);
        this.cosmetic = cosmeticRepository.findCosmetic(cosmeticId).orElseThrow(() -> new NullPointerException("Cosmetic not found: " + cosmeticId));
        this.languagePack = Meybee.getInstance().getProvider(LanguageRepository.class).loadPack("cosmetics");

        this.compensation = deserializeCompensation(configuration, deserializationContext);
    }

    @Override
    public IconSupplier iconSupplier() {
        return user -> cosmetic.getIcon().supply(user, cosmetic);
    }

    @Override
    public String translateName(User viewer) {
        return cosmetic.translateName(viewer, getLanguagePack());
    }

    @Override
    public @Nullable String[] translateLore(User viewer) {
        String categoryName = getLanguagePack().translate(viewer, "category-" + cosmetic.getCategory());
        return getLanguagePack().translate(viewer, "cosmetic-entry-lore",
            cosmetic.getRarity().getColor() + getLanguagePack().translate(viewer, "rarity-" + cosmetic.getRarity().name()),
            categoryName
        ).split("\n");
    }

    @Override
    protected CompletableFuture<GiveResult> giveTo_(User user) {
        CosmeticRepository cosmeticRepository = Meybee.getInstance().getProvider(CosmeticRepository.class);
        return cosmeticRepository.getPlayer(user.getUniqueId()).thenApply(inventory -> {
            Purchase purchase = new Purchase(System.currentTimeMillis(), "shop", -1, null);
            CosmeticContext context = cosmetic.getExecutor().createContext(user.getUniqueId(), purchase, new HashMap<>());
            inventory.unlockCosmetic(cosmetic, context);
            return successResult();
        }).exceptionally(throwable -> {
            return errorResult(user, throwable, "cosmeticId=" + cosmetic.getId());
        });
    }

    @Override
    public @Nullable Product getCompensation() {
        return compensation;
    }

    @Override
    public CompletableFuture<Boolean> hasOwned(User user) {
        CosmeticRepository cosmeticRepository = Meybee.getInstance().getProvider(CosmeticRepository.class);
        return cosmeticRepository.getPlayer(user.getUniqueId()).thenApply(inventory -> {
            return inventory.findContext(cosmetic).isPresent();
        });
    }

    @Override
    public LanguagePack getLanguagePack() {
        return languagePack;
    }

    @Override
    public String toString() {
        return "Cosmetic (" + cosmetic.getId() + ")";
    }
}
