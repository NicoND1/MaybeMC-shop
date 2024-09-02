package net.maybemc.shop.headhunt;

import lombok.Data;
import lombok.Getter;
import net.maybemc.meybee.api.json.Config;
import net.maybemc.meybee.api.user.scope.texture.PlayerTexture;
import net.maybemc.meybee.spigot.warp.Warp;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/headhunt")
@Getter
public class HeadhuntConfig {
    private String componentName;
    private String componentSpawner;
    private NPC npc;

    @Data
    public static class NPC {
        private Warp warp;
        private PlayerTexture texture;
    }
}
