package net.maybemc.shop.lottery.gui;

import me.lucko.helper.menu.Gui;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.shop.lottery.LotteryChest;
import net.maybemc.shop.lottery.config.LotteryConfig;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.currency.Currency;
import net.maybemc.meybee.api.user.scope.currency.Wallet;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Nico_ND1
 */
public class OpenLotteryCommand implements CommandExecutor {
    private final LanguagePack languagePack;
    private final LotteryConfig config;

    public OpenLotteryCommand(LanguagePack languagePack, LotteryConfig config) {
        this.languagePack = languagePack;
        this.config = config;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Player player = (Player) sender;
        User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());

        Futures.addCallback(user.getUserScope(User.WALLET_KEY).loadValue(), new FutureCallback<Wallet>() {
            @Override
            public void onSuccess(Wallet userWallet) {
                Map<LotteryChest, Currency> chestCurrencies = new ConcurrentHashMap<>();
                for (LotteryChest chest : config.getChests()) {
                    chestCurrencies.put(chest, userWallet.getCurrency(chest.getCurrencyKey()));
                }

                Gui nextGui = new LotteryChestsGui(player, languagePack, chestCurrencies);
                nextGui.open();
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                FutureCallback.super.onFailure(throwable);
                player.sendMessage("Error loading currencies for chests");
            }
        }, HelperExecutors.sync());
        return true;
    }
}
