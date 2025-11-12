package net.maybemc.shop.headhunt.spawner;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.spigot.warp.Warp;
import net.maybemc.meybee.spigot.warp.WarpRepository;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.headhunt.Headhunt;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Nico_ND1
 */
@AllArgsConstructor
@NoArgsConstructor
public class HeadhuntSpawnerWarp implements HeadhuntSpawner {
    private World world;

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

            SpawnedHeadhuntHead spawnedHeadhuntHead = new SpawnedHeadhuntHead(headhunt, getLocation(warp), head.getComponentName(), i);
            spawnedHeads.add(spawnedHeadhuntHead);
        }
        return spawnedHeads;
    }

    private Location getLocation(Warp warp) {
        if (world == null) {
            return warp.toLocation();
        }
        return warp.toLocation(world);
    }
}
