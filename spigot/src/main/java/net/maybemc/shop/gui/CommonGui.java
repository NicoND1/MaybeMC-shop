package net.maybemc.shop.gui;

import me.lucko.helper.menu.Gui;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import org.bukkit.entity.Player;

/**
 * @author Nico_ND1
 */
abstract class CommonGui extends Gui {
    protected final User user;
    protected final LanguagePack languagePack;

    public CommonGui(Player player, int lines, LanguagePack languagePack, String titleKey) {
        super(player, lines, languagePack.translate(player.getUniqueId(), titleKey));
        this.user = Meybee.getInstance().getProvider(UserRepository.class).getUser(player.getUniqueId());
        this.languagePack = languagePack;
    }
}
