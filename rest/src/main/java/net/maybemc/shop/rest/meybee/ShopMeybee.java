package net.maybemc.shop.rest.meybee;

import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.MeybeeInstanceHolder;
import net.maybemc.meybee.api.database.Database;
import net.maybemc.meybee.api.database.DatabaseProvider;
import net.maybemc.meybee.api.json.GsonProvider;
import net.maybemc.meybee.api.protocol.PacketRegistry;
import net.maybemc.meybee.api.protocol.ProtocolConfig;
import net.maybemc.meybee.api.protocol.client.PacketClient;
import net.maybemc.meybee.common.CommonMeybee;
import net.maybemc.moogle.Moogle;
import net.maybemc.moogle.MoogleInstanceMeybee;
import net.maybemc.moogle.collector.ScheduledMoogleCollector;
import net.maybemc.moogle.objects.service.ServiceUsageSnapshotDatabaseService;
import net.maybemc.moogle.objects.service.ServiceUsageSnapshotGenerator;
import net.maybemc.shop.common.ShopPacketRegister;
import net.maybemc.shop.rest.ShopConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
@Service
@Order(Integer.MIN_VALUE)
public class ShopMeybee extends CommonMeybee {

    public ShopMeybee() {
        MeybeeInstanceHolder.setMeybee(this);

        boot();

        GsonProvider gsonProvider = getProvider(GsonProvider.class);
        try {
            gsonProvider.preLoadConfig(ShopConfig.class);
        } catch (IOException | InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
        }

        Moogle moogle = new MoogleInstanceMeybee();
        registerProvider(Moogle.class, moogle);

        moogle.registerService(new ServiceUsageSnapshotDatabaseService());
        moogle.registerCollector(new ScheduledMoogleCollector<>(10L, 10L, TimeUnit.SECONDS, new ServiceUsageSnapshotGenerator("Shop", 128)));
    }

    private void boot() {
        try {
            registerDefaultProviders();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Bean
    public PacketClient packetClient() {
        PacketRegistry packetRegistry = new PacketRegistry();
        ShopPacketRegister.registerPackets(packetRegistry);

        ProtocolConfig protocolConfig;
        try {
            protocolConfig = Meybee.getInstance().getProvider(GsonProvider.class).preLoadAndGetConfig(ProtocolConfig.class);
        } catch (IOException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        PacketClient packetClient = new PacketClient("shop", protocolConfig.getHost(), protocolConfig.getPort(), packetRegistry);
        packetClient.start();

        Meybee.getInstance().registerProvider(packetClient);
        return packetClient;
    }

    @Bean
    public ShopConfig config() {
        return getProvider(ShopConfig.class);
    }

    @Bean
    public Database database() {
        return getProvider(DatabaseProvider.class).getDatabase("shop");
    }

}
