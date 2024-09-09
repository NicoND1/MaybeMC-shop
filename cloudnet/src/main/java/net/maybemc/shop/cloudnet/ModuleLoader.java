package net.maybemc.shop.cloudnet;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.protocol.PacketRegistry;
import net.maybemc.meybee.api.protocol.server.PacketServer;
import net.maybemc.shop.common.ShopPacketRegister;

/**
 * @author Nico_ND1
 */
public class ModuleLoader {
    public static void init() {
        PacketServer packetServer = Meybee.getInstance().getProvider(PacketServer.class, PacketRegistry.DEFAULT_NAME);
        PacketRegistry packetRegistry = packetServer.getPacketRegistry();
        ShopPacketRegister.registerPackets(packetRegistry);
    }
}
