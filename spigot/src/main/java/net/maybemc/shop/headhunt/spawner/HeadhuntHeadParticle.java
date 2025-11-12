package net.maybemc.shop.headhunt.spawner;

import lombok.Data;
import org.bukkit.Particle;

/**
 * @author Nico_ND1
 */
@Data
public class HeadhuntHeadParticle {
    private Particle particle;
    private int amount;
    private float speed;
    private float offsetX;
    private float offsetY;
    private float offsetZ;
    private int repeat;
}
