package net.maybemc.shop.headhunt.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.maybemc.shop.headhunt.Headhunt;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@Getter
public class HeadhuntStartEvent extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Headhunt headhunt;

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}
