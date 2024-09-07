package net.maybemc.shop.pass;

import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.shop.common.pass.PassProgress;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class PassCommand implements CommandExecutor {
    private final LanguagePack languagePack;
    private final PassRepository passRepository;

    public PassCommand(LanguagePack languagePack) {
        this.languagePack = languagePack;
        this.passRepository = Meybee.getInstance().getProvider(PassRepository.class);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        Player player = (Player) commandSender;

        this.passRepository.getCurrentPass().ifPresentOrElse(pass -> {
            User user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
            Futures.addCallback(user.getUserScope(this.passRepository.progressScopeKey()).loadValue(), new FutureCallback<>() {
                @Override
                public void onSuccess(PassProgress progress) {
                    PassGui gui = new PassGui(player, progress, languagePack);
                    gui.open();
                }

                @Override
                public void onFailure(@NotNull Throwable throwable) {
                    FutureCallback.super.onFailure(throwable);
                }
            }, HelperExecutors.sync(), 5L, TimeUnit.SECONDS);
        }, () -> {
            player.sendMessage(languagePack.translate(player.getUniqueId(), "pass-no-pass-active"));
        });
        return true;
    }
}
