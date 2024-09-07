package net.maybemc.shop.common;

import net.maybemc.meybee.api.protocol.PacketRegistry;
import net.maybemc.shop.common.pass.protocol.PassExpirePacket;
import net.maybemc.shop.common.pass.protocol.PassReloadPacket;

/**
 * @author Nico_ND1
 */
public final class ShopPacketRegister {
    private ShopPacketRegister() {
    }

    public static void registerPackets(PacketRegistry registry) {
        registry.register(42540, PassExpirePacket.class);
        registry.register(42541, PassReloadPacket.class);
    }
}
