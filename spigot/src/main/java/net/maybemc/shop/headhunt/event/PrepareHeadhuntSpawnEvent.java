package net.maybemc.shop.headhunt.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.maybemc.shop.headhunt.Headhunt;
import net.maybemc.shop.headhunt.spawner.HeadhuntSpawner;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@Getter
@Setter
public class PrepareHeadhuntSpawnEvent extends Event implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Headhunt headhunt;
    private final Headhunt.ComponentHead head;
    private HeadhuntSpawner spawner;

    private boolean cancelled;

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
