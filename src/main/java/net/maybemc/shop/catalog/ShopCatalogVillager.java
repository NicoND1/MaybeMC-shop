package net.maybemc.shop.catalog;

import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.spigot.hologram.Hologram;
import net.maybemc.meybee.spigot.hologram.HologramImpl;
import net.maybemc.meybee.spigot.hologram.HologramLine;
import net.maybemc.meybee.spigot.hologram.update.TimedUpdateStrategy;
import org.bukkit.Location;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.world.ChunkLoadEvent;

import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class ShopCatalogVillager implements Listener {
    private final LanguagePack languagePack;
    private final ShopCatalog catalog;
    private final Location location;
    private Villager entity;
    private boolean titleSwitch;

    public ShopCatalogVillager(LanguagePack languagePack, ShopCatalog catalog) {
        this.languagePack = languagePack;
        this.catalog = catalog;
        this.location = catalog.getVillagerSpawn().toLocation();

        Hologram hologram = new HologramImpl(catalog.getVillagerSpawn().toLocation());
        hologram.addLine(HologramLine.create(0, this::getTitle, new TimedUpdateStrategy(1L, TimeUnit.SECONDS) {
            @Override
            public void onUpdate() {
                super.onUpdate();
                titleSwitch = !titleSwitch;
            }
        }));
        hologram.spawn();

        spawn();
    }

    private String getTitle(User user) {
        return languagePack.translate(user, "catalog-title-" + catalog.name() + "-" + (titleSwitch ? "1" : "2"));
    }

    private void spawn() {
        entity = location.getWorld().spawn(location, Villager.class);
        entity.setAI(false);
        entity.setSilent(true);
        entity.setProfession(Villager.Profession.FISHERMAN);
        entity.setVillagerType(Villager.Type.SNOW);
        entity.setAdult();
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        if (event.getChunk().equals(location.getChunk())) {
            if (entity == null || entity.isDead()) {
                spawn();
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        if (event.getRightClicked().equals(entity)) {
            event.setCancelled(true);
            event.getPlayer().performCommand("shopcatalog " + catalog.name());
        }
    }

}
