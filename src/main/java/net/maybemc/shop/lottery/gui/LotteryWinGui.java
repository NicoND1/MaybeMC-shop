package net.maybemc.shop.lottery.gui;

import me.lucko.helper.item.ItemStackBuilder;
import me.lucko.helper.menu.Gui;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.item.LotteryItem;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.currency.Currency;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.meybee.spigot.config.GlobalDesignConfig;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class LotteryWinGui extends Gui {
    private final User user;
    private final LanguagePack languagePack;
    private final LotteryChest chest;
    private final LotteryItem win;
    private final LotteryItem.GiveResult giveResult;

    public LotteryWinGui(Player player, LanguagePack languagePack, LotteryChest chest,
                         LotteryItem win, LotteryItem.GiveResult giveResult) {
        super(player, 3, languagePack.translate(player.getUniqueId(), "lottery-win-gui-title"));
        this.user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        this.languagePack = languagePack;
        this.chest = chest;
        this.win = win;
        this.giveResult = giveResult;
    }

    @Override
    public void redraw() {
        if (isFirstDraw()) {
            GlobalDesignConfig designConfig = Meybee.getInstance().getProvider(GlobalDesignConfig.class);
            designConfig.drawGlass(this, user, 0, 2);
            setItem(18, ItemStackBuilder.of(designConfig.getBackItemFor(user))
                .buildConsumer(event -> {
                    getPlayer().performCommand("openlottery");
                    getPlayer().playSound(getPlayer(), Sound.UI_BUTTON_CLICK, 1F, 1F);
                }));
        }

        switch (giveResult) {
            case SUCCESS -> {
                draw();
            }
            case DOUBLED -> {
                drawWithConsolation();
            }
            case ERROR -> {
                close();
            }
        }

        drawStartSpinItem();
    }

    private void draw() {
        drawWin(13);
    }

    private void drawWithConsolation() {
        drawWin(11);

        setItem(13, ItemStackBuilder.of(Material.PLAYER_HEAD)
            .name(languagePack.translate(getPlayer().getUniqueId(), "lottery-win-gui-consolation-item"))
            .texture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTliZjMyOTJlMTI2YTEwNWI1NGViYTcxM2FhMWIxNTJkNTQxYTFkODkzODgyOWM1NjM2NGQxNzhlZDIyYmYifX19")
            .buildItem().build());

        setItem(15, ItemStackBuilder.of(win.getConsolationPrice().getIcon())
            .name(win.getConsolationPrice().translateName(getPlayer().getUniqueId()))
            .lore(win.getConsolationPrice().translateLore(getPlayer().getUniqueId()))
            .buildItem().build());
    }

    private void drawWin(int slot) {
        setItem(slot - 9, ItemStackBuilder.of(win.getRarity().getGlassItem()).buildItem().build());
        setItem(slot, ItemStackBuilder.of(win.buildIcon(user)).buildItem().build());
        setItem(slot + 9, ItemStackBuilder.of(win.getRarity().getGlassItem()).buildItem().build());
    }

    private void drawStartSpinItem() {
        String chestName = languagePack.translate(getPlayer().getUniqueId(), "lottery-chest-" + chest.getId());
        Wallet userWallet = user.getUserScope(User.WALLET_KEY).getValueSyncSilent(250L, TimeUnit.SECONDS);
        Currency currency = userWallet.getCurrency(chest.getCurrencyKey());

        setItem(26, ItemStackBuilder.of(chest.getIcon())
            .name(languagePack.translate(getPlayer().getUniqueId(), "lottery-win-gui-respin-item-name", chestName, currency.getValue()))
            .lore(languagePack.translate(getPlayer().getUniqueId(), "lottery-win-gui-respin-item-lore", chestName, currency.getValue()).split("\n"))
            .buildConsumer(event -> {
                if (event.isLeftClick()) {
                    if (currency.hasEnough(1)) {
                        startSpin();
                    } else {
                        getPlayer().sendMessage(languagePack.translate(getPlayer().getUniqueId(), "lottery-chests-gui-spin-not-enough"));
                    }
                }
            }));
    }

    private void startSpin() {
        useChest(1);

        Gui nextGui = new LotterySpinGui(getPlayer(), languagePack, chest, () -> {
            useChest(-1);
        });
        nextGui.open();
    }

    private void useChest(int chestAmount) {
        user.getUserScope(User.WALLET_KEY).publish(PublisherType.DATABASE, Wallet.createUpdate(chest.getCurrencyKey(), -chestAmount));
    }
}
