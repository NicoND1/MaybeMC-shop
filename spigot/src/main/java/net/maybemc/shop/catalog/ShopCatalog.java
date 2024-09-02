package net.maybemc.shop.catalog;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.spigot.npc.NPCConfiguration;
import org.bukkit.Material;

import java.util.List;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@NoArgsConstructor
public class ShopCatalog {
    private String name;
    private List<ShopCatalogCategory> categories;
    private NPCConfiguration npcConfiguration;
    private Integer infoItemSlot;
    private Material infoItemType;

    public String name() {
        return name;
    }

    public List<ShopCatalogCategory> categories() {
        return categories;
    }

    public NPCConfiguration getNpcConfiguration() {
        return npcConfiguration;
    }

    public Integer getInfoItemSlot() {
        return infoItemSlot;
    }

    public Material getInfoItemType() {
        return infoItemType;
    }
}
