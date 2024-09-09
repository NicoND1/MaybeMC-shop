package net.maybemc.shop.pass;

import me.lucko.helper.menu.Gui;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.shop.pass.event.PassExpireEvent;
import net.maybemc.shop.pass.event.PassLoadEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * @author Nico_ND1
 */
public class PassListener implements Listener {
    private final PassRepository repository;

    public PassListener(PassRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void onPassExpire(PassExpireEvent event) {
        invalidateUserScopes();
    }

    @EventHandler
    public void onPassLoad(PassLoadEvent event) {
        invalidateUserScopes();
    }

    private void invalidateUserScopes() {
        UserRepository userRepository = Meybee.getInstance().getProvider(UserRepository.class);
        for (User totalUser : userRepository.getTotalUsers()) {
            totalUser.getUserScope(repository.progressScopeKey()).invalidateValue();
        }

        for (PassGui openGui : Gui.getOpenGuis(PassGui.class)) {
            openGui.close();
        }
    }
}
