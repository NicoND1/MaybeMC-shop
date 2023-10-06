package net.maybemc.shop.catalog;

import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.spigot.hologram.spigot.SpigotHologram;
import net.maybemc.meybee.spigot.hologram.spigot.SpigotHologramLine;
import net.maybemc.meybee.spigot.hologram.update.TimedUpdateStrategy;
import net.maybemc.meybee.spigot.npc.NPC;
import net.maybemc.meybee.spigot.npc.NPCInteractEvent;
import org.bukkit.event.inventory.ClickType;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * @author Nico_ND1
 */
public class ShopCatalogNPC implements Consumer<NPCInteractEvent> {
    private final LanguagePack languagePack;
    private final ShopCatalog catalog;
    private boolean titleSwitch;

    public ShopCatalogNPC(LanguagePack languagePack, ShopCatalog catalog) {
        this.languagePack = languagePack;
        this.catalog = catalog;
    }

    public void spawn() {
        NPC npc = catalog.getNpcConfiguration().createNPC();
        npc.registerListener(this);
        npc.spawn();

        SpigotHologram hologram = new SpigotHologram(npc.getLocation());
        hologram.addLine(SpigotHologramLine.create(0, this::getTitle, new TimedUpdateStrategy(1L, TimeUnit.SECONDS) {
            @Override
            public void onUpdate() {
                super.onUpdate();
                titleSwitch = !titleSwitch;
            }
        }));
        hologram.spawn();
    }

    private String getTitle(User user) {
        return languagePack.translate(user, "catalog-title-" + catalog.name() + "-" + (titleSwitch ? "1" : "2"));
    }

    @Override
    public void accept(NPCInteractEvent event) {
        if (event.clickType() == ClickType.RIGHT) {
            event.player().performCommand("shopcatalog " + catalog.name());
        }
    }
}
