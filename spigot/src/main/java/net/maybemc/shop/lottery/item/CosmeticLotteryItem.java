package net.maybemc.shop.lottery.item;

import com.google.common.base.Objects;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.cosmetics.Cosmetic;
import net.maybemc.cosmetics.CosmeticRarity;
import net.maybemc.cosmetics.CosmeticRepository;
import net.maybemc.cosmetics.context.CosmeticContext;
import net.maybemc.cosmetics.price.Purchase;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.i18n.LanguageRepository;
import net.maybemc.meybee.api.user.User;
import net.maybemc.shop.lottery.ConsolationPrice;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public class CosmeticLotteryItem implements LotteryItem {
    private final Cosmetic cosmetic;
    private final double probability;
    private final WinAnimation winAnimation;
    private final ConsolationPrice consolationPrice;
    private final LanguagePack languagePack;

    public CosmeticLotteryItem(Cosmetic cosmetic, double probability, WinAnimation winAnimation, ConsolationPrice consolationPrice, LanguagePack languagePack) {
        this.cosmetic = cosmetic;
        this.probability = probability;
        this.winAnimation = winAnimation;
        this.consolationPrice = consolationPrice;
        this.languagePack = languagePack;
    }

    public CosmeticLotteryItem(JsonObject jsonObject, JsonDeserializationContext context) {
        CosmeticRepository repository = Meybee.getInstance().getProvider(CosmeticRepository.class);
        String cosmeticId = jsonObject.get("cosmeticId").getAsString();
        this.cosmetic = repository.findCosmetic(cosmeticId).orElseThrow(() -> new RuntimeException("Cosmetic not found: " + cosmeticId));
        this.probability = jsonObject.get("probability").getAsDouble();
        if (jsonObject.has("winAnimation")) {
            this.winAnimation = WinAnimation.valueOf(jsonObject.get("winAnimation").getAsString());
        } else {
            this.winAnimation = WinAnimation.NONE;
        }
        if (jsonObject.has("consolationPrice")) {
            this.consolationPrice = context.deserialize(jsonObject.get("consolationPrice"), ConsolationPrice.class);
        } else {
            this.consolationPrice = null;
        }
        this.languagePack = Meybee.getInstance().getProvider(LanguageRepository.class).loadPack("cosmetics");
    }

    @Override
    public double getProbability() {
        return probability;
    }

    @Override
    public CosmeticRarity getRarity() {
        return cosmetic.getRarity();
    }

    @Override
    public ItemStack getIcon(User target) {
        return cosmetic.getIcon().supply(target, cosmetic);
    }

    @Override
    public String translateName(UUID target) {
        return cosmetic.getRarity().getColor() + getLanguagePack().translate(target, "cosmetic-" + cosmetic.getId() + "-name");
    }

    @Override
    public String[] translateLore(UUID target) {
        LanguagePack languagePack = getLanguagePack();
        String categoryName = languagePack.translate(target, "category-" + cosmetic.getCategory());
        return languagePack.translate(target, "cosmetic-entry-lore",
            cosmetic.getRarity().getColor() + languagePack.translate(target, "rarity-" + cosmetic.getRarity().name()),
            categoryName
        ).split("\n");
    }

    @Override
    public @Nullable String[] translateRequiredLore(UUID target) {
        return translateLore(target);
    }

    @Override
    public WinAnimation getWinAnimation() {
        return winAnimation;
    }

    @Override
    public CompletableFuture<GiveResult> give(User target) {
        CosmeticRepository cosmeticRepository = Meybee.getInstance().getProvider(CosmeticRepository.class);
        return cosmeticRepository.getPlayer(target.getUniqueId()).thenApplyAsync(inventory -> {
            if (inventory.findContext(cosmetic).isPresent()) {
                return GiveResult.DOUBLED;
            }

            Purchase purchase = new Purchase(System.currentTimeMillis(), "lottery", 1, null);
            CosmeticContext context = cosmetic.getExecutor().createContext(target.getUniqueId(), purchase, new HashMap<>());
            inventory.unlockCosmetic(cosmetic, context);
            return GiveResult.SUCCESS;
        }, HelperExecutors.asyncHelper()).exceptionally(throwable -> {
            Meybee.getLogger().log(Level.WARNING, "Error giving cosmetic lottery item to " + target + ": " + cosmetic.getId(), throwable);
            return GiveResult.ERROR;
        });
    }

    @Override
    public @Nullable ConsolationPrice getConsolationPrice() {
        return consolationPrice;
    }

    private LanguagePack getLanguagePack() {
        return languagePack;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CosmeticLotteryItem that = (CosmeticLotteryItem) o;
        return Objects.equal(cosmetic, that.cosmetic);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cosmetic);
    }
}
