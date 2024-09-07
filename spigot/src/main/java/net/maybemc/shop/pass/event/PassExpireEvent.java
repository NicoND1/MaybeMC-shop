package net.maybemc.shop.pass.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.maybemc.shop.common.pass.Pass;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@Getter
public class PassExpireEvent extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Pass pass;

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
