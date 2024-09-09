package net.maybemc.shop.pass;

import lombok.Data;
import net.maybemc.meybee.api.user.scope.texture.PlayerTexture;
import net.maybemc.meybee.spigot.warp.Warp;

/**
 * @author Nico_ND1
 */
@Data
public class PassNPCConfig {
    private Warp warp;
    private PlayerTexture skin;
}
