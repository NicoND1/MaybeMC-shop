package net.maybemc.shop.headhunt;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.spigot.warp.Warp;
import net.maybemc.meybee.spigot.warp.WarpRepository;
import net.maybemc.shop.ShopPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Nico_ND1
 */
public class HeadhuntSpawnerWarp implements HeadhuntSpawner {
    @Override
    public List<SpawnedHeadhuntHead> spawnHeads(Headhunt headhunt, Headhunt.ComponentHead head) {
        List<SpawnedHeadhuntHead> spawnedHeads = new ArrayList<>();

        WarpRepository warpRepository = Meybee.getInstance().getProvider(WarpRepository.class, "headhunt");
        String namePrefix = headhunt.getName() + "-" + head.getComponentName() + "-";
        for (int i = 0; i < head.getMaxId(); i++) {
            Warp warp = warpRepository.getWarp(namePrefix + i);
            if (warp == null) {
                ShopPlugin.LOGGER.warning("Could not find warp for headhunt " + headhunt.getName() + " and component " + head.getComponentName() + " with id " + i);
                continue;
            }

            SpawnedHeadhuntHead spawnedHeadhuntHead = new SpawnedHeadhuntHead(headhunt, warp.toLocation(), head.getComponentName(), i);
            spawnedHeads.add(spawnedHeadhuntHead);
        }
        return spawnedHeads;
    }
}
