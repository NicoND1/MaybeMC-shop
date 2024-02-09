package net.maybemc.shop.headhunt;

import lombok.Data;
import net.maybemc.meybee.spigot.config.Sound;
import net.maybemc.shop.product.Product;
import org.bukkit.inventory.ItemStack;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author Nico_ND1
 */
@Data
public class Headhunt {
    private String name;
    private Date startTime;
    private Date endTime;
    private Map<String, List<Product>> componentRewards; // TODO: move into head object (and maybe rename)
    private List<Product> finishRewards;
    private ItemStack headItem;
    private List<ComponentHead> heads;
    private HeadhuntHeadParticle headParticle;
    private Sound collectSound;

    public int countComponentHeads(String componentName) {
        return heads.stream().filter(head -> head.getComponentName().equals(componentName)).mapToInt(ComponentHead::getMaxId).sum();
    }

    public int countTotalHeads() {
        return heads.stream().mapToInt(ComponentHead::getMaxId).sum();
    }

    public boolean isActive() {
        if (startTime == null && endTime == null) {
            return true;
        } else if (startTime == null) {
            return new Date().before(endTime);
        } else if (endTime == null) {
            return new Date().after(startTime);
        } else {
            Date now = new Date();
            return now.after(startTime) && now.before(endTime);
        }
    }

    public String getName() {
        return name;
    }

    @Data
    public static class ComponentHead {
        private String componentName;
        private int maxId;
    }
}
