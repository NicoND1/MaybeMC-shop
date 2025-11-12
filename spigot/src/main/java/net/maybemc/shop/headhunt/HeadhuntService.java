package net.maybemc.shop.headhunt;

import com.destroystokyo.paper.ParticleBuilder;
import me.lucko.helper.Schedulers;
import me.lucko.helper.terminable.Terminable;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.UserScopeKey;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologram;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologramLine;
import net.maybemc.meybee.spigot.hologram.update.TimedUpdateStrategy;
import net.maybemc.meybee.spigot.npc.MeybeeNPC;
import net.maybemc.meybee.spigot.npc.NPC;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.headhunt.event.HeadhuntStartEvent;
import net.maybemc.shop.headhunt.event.HeadhuntStopEvent;
import net.maybemc.shop.headhunt.event.PrepareHeadhuntSpawnEvent;
import net.maybemc.shop.headhunt.spawner.HeadhuntHeadParticle;
import net.maybemc.shop.headhunt.spawner.HeadhuntSpawner;
import net.maybemc.shop.headhunt.spawner.HeadhuntSpawnerWarp;
import net.maybemc.shop.headhunt.spawner.SpawnedHeadhuntHead;
import net.maybemc.shop.product.Product;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.event.inventory.ClickType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Nico_ND1
 */
public class HeadhuntService {
    public static final UserScopeKey<Headhunter> SCOPE_KEY = UserScopeKey.createKey("headhunt", Headhunter.class, new HeadhunterPublisher());

    private final LanguagePack languagePack;

    private final HeadhuntGlobalConfig globalConfig;
    private final HeadhuntConfig config;

    private Headhunt activeHeadhunt;
    private List<SpawnedHeadhuntHead> spawnedHeads;
    private final Lock spawnedHeadsLock = new ReentrantLock();
    private Terminable headhuntDecorationTerminable;
    private int particleTick;

    public HeadhuntService(LanguagePack languagePack, HeadhuntGlobalConfig globalConfig, HeadhuntConfig config) {
        this.languagePack = languagePack;
        this.globalConfig = globalConfig;
        this.config = config;

        Schedulers.sync().runRepeating(this::update, 1L, TimeUnit.SECONDS, 30L, TimeUnit.SECONDS);
        Schedulers.sync().runRepeating(this::tickParticle, 20L, 1L);
    }

    public Product getRandomReward() {
        return globalConfig.getHeadReward();
    }

    public String getOwnComponentName() {
        return config.getComponentName();
    }

    public void update() {
        globalConfig.getActiveHeadhunt().ifPresentOrElse(headhunt -> {
            if (headhunt != this.activeHeadhunt) {
                if (this.activeHeadhunt != null) {
                    stopHeadhunt(this.activeHeadhunt);
                }
                startHeadhunt(headhunt);
            }
        }, () -> {
            if (this.activeHeadhunt != null) {
                stopHeadhunt(this.activeHeadhunt);
            }
        });
    }

    public void startHeadhunt(Headhunt headhunt) {
        HeadhuntSpawner spawner = new HeadhuntSpawnerWarp();
        this.spawnedHeads = new ArrayList<>();

        for (Headhunt.ComponentHead head : headhunt.getHeads()) {
            if (!head.getComponentName().equals(config.getComponentName())) {
                continue;
            }

            PrepareHeadhuntSpawnEvent event = new PrepareHeadhuntSpawnEvent(headhunt, head, spawner, false);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                continue;
            }

            HeadhuntSpawner spawnerToUse = event.getSpawner();
            List<SpawnedHeadhuntHead> spawnedHeads = spawnerToUse.spawnHeads(headhunt, head);
            this.spawnedHeads.addAll(spawnedHeads);
        }

        this.headhuntDecorationTerminable = decorateHeadhunt(headhunt);
        this.activeHeadhunt = headhunt;

        Bukkit.getPluginManager().callEvent(new HeadhuntStartEvent(headhunt));

        ShopPlugin.LOGGER.info("Started headhunt " + headhunt.getName() + " with " + this.spawnedHeads.size() + " heads");
    }

    private Terminable decorateHeadhunt(Headhunt headhunt) {
        HeadhuntConfig.NPC npcConfig = config.getNpc();
        AtomicReference<NPC> npcReference = new AtomicReference<>();
        AtomicReference<DistanceHologram> titleHologramReference = new AtomicReference<>();
        if (npcConfig != null) {
            NPC npc = new MeybeeNPC(npcConfig.getWarp().toLocation(), npcConfig.getTexture());
            npc.registerListener(event -> {
                if (event.clickType() == ClickType.RIGHT) {
                    HeadhuntGui.openGui(event.player());
                    event.player().playSound(event.player(), Sound.UI_BUTTON_CLICK, 1F, 1F);
                }
            });
            npc.spawn();

            int totalCount = headhunt.countTotalHeads();

            DistanceHologram titleHologram = new DistanceHologram(npcConfig.getWarp().toLocation().clone().add(0, 0.8, 0), 50.0D);
            titleHologram.addLine(DistanceHologramLine.create(1, user -> languagePack.translate(user, "headhunt-npc-" + headhunt.getName() + "-title"), new TimedUpdateStrategy(10L, TimeUnit.SECONDS)));
            titleHologram.addLine(DistanceHologramLine.create(0, user -> {
                int ownCount = 0;
                UserScope<Headhunter> userScope = user.getUserScope(HeadhuntService.SCOPE_KEY);
                if (userScope.hasValueLoaded()) {
                    Headhunter headhunter = userScope.getValueSyncSilent();
                    ownCount = headhunter.countTotalCollectedHeads();
                }

                return languagePack.translate(user, "headhunt-npc-" + headhunt.getName() + "-subtitle", ownCount, totalCount);
            }, new TimedUpdateStrategy(10L, TimeUnit.SECONDS)));
            titleHologram.spawn();

            npcReference.set(npc);
            titleHologramReference.set(titleHologram);
        }

        return () -> {
            if (npcReference.get() != null) {
                npcReference.get().despawn();
            }
            if (titleHologramReference.get() != null) {
                titleHologramReference.get().remove();
            }
        };
    }

    public void stopHeadhunt(Headhunt headhunt) {
        if (this.spawnedHeads != null) {
            for (SpawnedHeadhuntHead spawnedHead : this.spawnedHeads) {
                spawnedHead.remove();
            }
            this.spawnedHeads = null;
        }

        if (this.headhuntDecorationTerminable != null) {
            this.headhuntDecorationTerminable.closeAndReportException();
        }

        this.activeHeadhunt = null;

        Bukkit.getPluginManager().callEvent(new HeadhuntStopEvent(headhunt));

        for (User totalUser : Meybee.getInstance().getProvider(UserRepository.class).getTotalUsers()) {
            totalUser.getUserScope(SCOPE_KEY).invalidateValue();
        }

        ShopPlugin.LOGGER.info("Stopped headhunt " + headhunt.getName());
    }

    private void tickParticle() {
        if (activeHeadhunt != null && activeHeadhunt.getHeadParticle() != null) {
            HeadhuntHeadParticle headParticle = activeHeadhunt.getHeadParticle();

            if (particleTick++ % headParticle.getRepeat() == 0) {
                ParticleBuilder particleBuilder = new ParticleBuilder(headParticle.getParticle())
                    .count(headParticle.getAmount())
                    .offset(headParticle.getOffsetX(), headParticle.getOffsetY(), headParticle.getOffsetZ())
                    .extra(headParticle.getSpeed());

                for (SpawnedHeadhuntHead spawnedHead : spawnedHeads) {
                    DistanceHologram hologram = spawnedHead.getHologram();

                    particleBuilder
                        .location(spawnedHead.getLocation().clone().add(0, 1, 0))
                        .receivers(hologram.getObservingPlayers())
                        .spawn();
                }

                HeadhuntConfig.NPC npcConfig = config.getNpc();
                if (npcConfig != null) {
                    particleBuilder
                        .location(npcConfig.getWarp().toLocation())
                        .receivers(50)
                        .spawn();
                }
            }
        }
    }

    public Headhunt getActiveHeadhunt() {
        return activeHeadhunt;
    }

    public List<SpawnedHeadhuntHead> getSpawnedHeads() {
        try {
            this.spawnedHeadsLock.lock();
            return this.spawnedHeads;
        } finally {
            this.spawnedHeadsLock.unlock();
        }
    }

    public void addSpawnedHeads(List<SpawnedHeadhuntHead> heads) {
        try {
            this.spawnedHeadsLock.lock();
            this.spawnedHeads.addAll(heads);
        } finally {
            this.spawnedHeadsLock.unlock();
        }
    }

    public void removeSpawnedHeads(World world) {
        try {
            this.spawnedHeadsLock.lock();
            this.spawnedHeads.removeIf(head -> world.equals(head.getLocation().getWorld()));
        } finally {
            this.spawnedHeadsLock.unlock();
        }
    }

    public List<HeadhuntComponent> getComponents() {
        return globalConfig.getComponents();
    }
}
