package net.maybemc.shop.headhunt;

import java.util.List;

/**
 * @author Nico_ND1
 */
public interface HeadhuntSpawner {
    List<SpawnedHeadhuntHead> spawnHeads(Headhunt headhunt, Headhunt.ComponentHead head);
}
