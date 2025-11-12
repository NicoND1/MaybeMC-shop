package net.maybemc.shop.headhunt.spawner;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologram;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologramLine;
import net.maybemc.shop.headhunt.Headhunt;
import net.maybemc.shop.headhunt.HeadhuntService;
import net.maybemc.shop.headhunt.Headhunter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * @author Nico_ND1
 */
public class SpawnedHeadhuntHead {
    private final String componentName;
    private final int id;
    private final Location location;
    private final DistanceHologram hologram;

    public SpawnedHeadhuntHead(Headhunt headhunt, Location location, String componentName, int id) {
        this.componentName = componentName;
        this.id = id;
        this.location = location;

        this.hologram = new DistanceHologram(location.clone().subtract(0, 0.75, 0), 100.0D, this::canSee);
        ItemStack headItem = headhunt.getHeadItem();
        this.hologram.addLine(DistanceHologramLine.create(0, (String) null).dontSendText().setEquipment(EquipmentSlot.HEAD, headItem));
        this.hologram.spawn();
    }

    public void remove() {
        this.hologram.remove();
    }

    private boolean canSee(Player player) {
        UserRepository userRepository = Meybee.getInstance().getProvider(UserRepository.class);
        User user = userRepository.getUser(player.getUniqueId());
        UserScope<Headhunter> userScope = user.getUserScope(HeadhuntService.SCOPE_KEY);
        if (userScope.hasValueLoaded()) {
            Headhunter headhunter = userScope.getValueSyncSilent();
            if (headhunter != null) {
                return !headhunter.hasCollectedHead(componentName, id);
            }
        }

        if (!userScope.hasValueLoading()) {
            userScope.loadValue();
        }
        return false; // TODO: when loaded spawn hologram again
    }

    public String getComponentName() {
        return componentName;
    }

    public int getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public DistanceHologram getHologram() {
        return hologram;
    }
}
