package net.maybemc.shop.pass;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import me.lucko.helper.menu.Item;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.DurationTranslator;
import net.maybemc.meybee.api.i18n.DurationTranslatorBuilder;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.common.ProductData;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassLevel;
import net.maybemc.shop.common.pass.PassProgress;
import net.maybemc.shop.common.pass.PassProgressContext;
import net.maybemc.shop.common.pass.PassReward;
import net.maybemc.shop.product.Product;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public class PassGui extends Gui {
    private static final int CURSOR_MOVEMENT = 1;

    private final Pass pass;
    private final PassProgress progress;
    private final LanguagePack languagePack;

    private int cursor = 0;
    private boolean collecting;

    public PassGui(Player player, PassProgress progress, LanguagePack languagePack) {
        super(player, 4, languagePack.translate(player.getUniqueId(), "pass-gui-title"));

        PassRepository repository = Meybee.getInstance().getProvider(PassRepository.class);
        this.pass = repository.getCurrentPass().orElseThrow(NullPointerException::new);
        if (progress.getPassId() != this.pass.getId()) {
            throw new IllegalArgumentException("Progress does not match the current pass for " + player.getUniqueId());
        }

        this.progress = progress;
        this.languagePack = languagePack;

        setDefaultCursor();
    }

    private void setDefaultCursor() {
        int lastUnlockedLevel = this.pass.getLevel(this.progress).getLevel();
        cursor = Math.max(0, Math.min(lastUnlockedLevel - 5, this.pass.getLevels().size() - 9));
    }

    @Override
    public void redraw() {
        if (isFirstDraw()) {
            GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
            designConfig.drawGlass(this, getPlayer(), 0, 3);

            setItem(3, Item.builder(designConfig.getPreviousPageItemFor(getPlayer())).bind(ClickType.LEFT, this::moveCursorToLeft).build());
            setItem(5, Item.builder(designConfig.getNextPageItemFor(getPlayer())).bind(ClickType.LEFT, this::moveCursorToRight).build());
        }

        drawQuestBook();
        drawProgress();
        drawInformation();
        drawLevels();
    }

    private void drawQuestBook() {
        setItem(1, ItemStackBuilder.of(Material.WRITABLE_BOOK)
            .name(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-quests-name"))
            .lore(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-quests-lore").split("\n"))
            .build(ClickType.LEFT, () -> {
                getPlayer().performCommand("openquests");
                getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
            }));
    }

    private void drawProgress() {
        PassProgressContext progressContext = PassProgressContext.of(this.pass, this.progress);
        Object[] args = new Object[] {progressContext.currentLevel().getLevel(), (int) this.progress.getExperience(), progressContext.getExperienceForNextLevel()};

        setItem(4, ItemStackBuilder.of(Material.EXPERIENCE_BOTTLE)
            .name(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-progress-name", args))
            .lore(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-progress-lore", args).split("\n"))
            .buildItem().build());
    }

    private void drawInformation() {
        DurationTranslator durationTranslator = DurationTranslatorBuilder.create()
            .timeUnits(TimeUnit.DAYS, TimeUnit.HOURS, TimeUnit.MINUTES)
            .mode(DurationTranslator.Mode.LONGEST_TIME_UNIT_WITH_NEXT_LOWER)
            .build();
        Object[] args = new Object[] {durationTranslator.translate(getPlayer().getUniqueId(), this.pass.getEndTime().getTime() - System.currentTimeMillis())};

        setItem(7, ItemStackBuilder.of(Material.CLOCK)
            .name(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-information-pass-name", args))
            .lore(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-information-pass-lore", args).split("\n"))
            .buildItem().build());
    }

    private void drawLevels() {
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(getPlayer().getUniqueId());
        PassLevel currentLevel = this.pass.getLevel(this.progress);

        int slot = 9;
        for (PassLevel level : getLevelsShown()) {
            boolean hasLevel = level.getLevel() <= currentLevel.getLevel();

            if (hasLevel) {
                setItem(slot, ItemStackBuilder.of(Material.LIME_STAINED_GLASS_PANE)
                    .amount(level.getLevel())
                    .name(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-level-name-reached", level.getLevel(), level.getExperience()))
                    .lore(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-level-lore-reached", level.getLevel(), level.getExperience()).split("\n"))
                    .buildItem().build());
            } else {
                setItem(slot, ItemStackBuilder.of(Material.WHITE_STAINED_GLASS_PANE)
                    .amount(level.getLevel())
                    .name(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-level-name-not-reached", level.getLevel(), level.getExperience(), this.progress.getExperience()))
                    .lore(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-level-lore-not-reached", level.getLevel(), level.getExperience(), this.progress.getExperience()).split("\n"))
                    .buildItem().build());
            }

            Optional<PassReward> rewardOptional = this.pass.findRewardByLevel(level.getLevel());
            if (rewardOptional.isPresent()) {
                PassReward reward = rewardOptional.get();
                drawReward(level.getLevel(), hasLevel, slot + 9, reward, user);
            } else {
                removeItem(slot + 9);
            }

            slot++;
        }
    }

    private void drawReward(int level, boolean hasLevel, int slot, PassReward reward, User user) {
        ProductData rewardData = reward.getProduct();
        if (rewardData == null) {
            ShopPlugin.LOGGER.warning("Pass reward " + reward.getId() + " has no product");
            // TODO: maybe show this in frontend? (as well as other similar behaviours)
            return;
        }

        Product product = PassRewardCache.resolve(rewardData);
        boolean hasCollected = this.progress.hasCollectedReward(level);
        String[] lore;
        if (hasLevel) {
            if (hasCollected) {
                lore = languagePack.translate(user, "pass-gui-level-reward-lore-collected", product.translateName(user)).split("\n");
            } else if (this.collecting) {
                lore = languagePack.translate(user, "pass-gui-level-reward-lore-collecting", product.translateName(user)).split("\n");
            } else {
                lore = languagePack.translate(user, "pass-gui-level-reward-lore-collect", product.translateName(user)).split("\n");
            }
        } else {
            lore = languagePack.translate(user, "pass-gui-level-reward-lore-not-reached").split("\n");
        }

        setItem(slot, ItemStackBuilder.of(product.iconSupplier().supplyIcon(user))
            .hideAttributes()
            .name(product.translateName(user))
            .lore(lore)
            .buildItem()
            .bind(ClickType.LEFT, () -> {
                if (hasLevel && !hasCollected) {
                    if (this.collecting) {
                        getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "pass-gui-level-reward-collecting"));
                        return;
                    }

                    this.collecting = true;
                    drawReward(level, hasLevel, slot, reward, user);

                    PassRepository repository = Meybee.getInstance().getProvider(PassRepository.class);
                    Futures.addCallback(repository.collectReward(this.pass, getPlayer().getUniqueId(), reward), new FutureCallback<>() {
                        @Override
                        public void onSuccess(Void unused) {
                            PassGui.this.progress.onRewardCollected(level);
                            PassGui.this.collecting = false;
                            redraw();

                            product.giveTo(user);
                            getPlayer().playSound(getPlayer(), Sound.ENTITY_PLAYER_LEVELUP, 1F, 1F);
                        }

                        @Override
                        public void onFailure(@NotNull Throwable throwable) {
                            ShopPlugin.LOGGER.log(Level.SEVERE, "Failed to collect reward " + reward.getId() + " for " + getPlayer().getUniqueId(), throwable);
                            getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "error"));
                            PassGui.this.collecting = false;
                        }
                    }, HelperExecutors.sync(), 10L, TimeUnit.SECONDS);
                }
            }).build());
    }

    private List<PassLevel> getLevelsShown() {
        List<PassLevel> levels = new ArrayList<>(9);
        for (int i = cursor; i < cursor + 9; i++) {
            this.pass.findLevel(i + 1).ifPresent(levels::add);
        }
        return levels;
    }

    private void moveCursorToRight() {
        this.cursor = Math.min(this.pass.getLevels().size() - 9, this.cursor + CURSOR_MOVEMENT);
        redraw();
        getPlayer().playSound(getPlayer(), Sound.ITEM_BOOK_PAGE_TURN, 1F, 1F);
    }

    private void moveCursorToLeft() {
        this.cursor = Math.max(0, this.cursor - CURSOR_MOVEMENT);
        redraw();
        getPlayer().playSound(getPlayer(), Sound.ITEM_BOOK_PAGE_TURN, 1F, 1F);
    }
}
