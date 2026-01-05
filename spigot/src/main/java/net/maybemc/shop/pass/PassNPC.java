package net.maybemc.shop.pass;

import me.lucko.helper.Events;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.texture.PlayerTexture;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologram;
import net.maybemc.meybee.spigot.hologram.packet.DistanceHologramLine;
import net.maybemc.meybee.spigot.hologram.update.TimedUpdateStrategy;
import net.maybemc.meybee.spigot.npc.MeybeeNPC;
import net.maybemc.meybee.spigot.npc.NPC;
import net.maybemc.meybee.spigot.warp.Warp;
import net.maybemc.shop.common.pass.PassProgress;
import net.maybemc.shop.common.pass.PassReward;
import net.maybemc.shop.pass.event.PassExpireEvent;
import net.maybemc.shop.pass.event.PassLoadEvent;
import org.bukkit.Sound;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public class PassNPC {
    private final LanguagePack languagePack;
    private final PlayerTexture skin;
    private final Warp warp;

    private NPC npc;
    private DistanceHologram hologram;

    public PassNPC(LanguagePack languagePack, PlayerTexture skin, Warp warp) {
        this.languagePack = languagePack;
        this.skin = skin;
        this.warp = warp;
    }

    public void spawn() {
        this.warp.toLocationWhenReady().thenAcceptAsync(location -> {
            PassRepository passRepository = Meybee.getInstance().getProvider(PassRepository.class);

            NPC npc = new MeybeeNPC(location, this.skin);
            npc.setLookAtPlayer(true);
            npc.registerListener(event -> {
                event.player().performCommand("pass");
                event.player().playSound(event.player(), Sound.UI_BUTTON_CLICK, 1F, 1F);
            });
            npc.spawn();

            DistanceHologram titleHologram = new DistanceHologram(location.clone().add(0, 0.8, 0), 50.0D);
            titleHologram.addLine(DistanceHologramLine.create(1, user -> {
                return languagePack.translate(user, "pass-npc-title" + (passRepository.getCurrentPass().isEmpty() ? "-empty" : ""));
            }, new TimedUpdateStrategy(10L, TimeUnit.SECONDS)));
            titleHologram.addLine(DistanceHologramLine.create(0, user -> {
                return passRepository.getCurrentPass().map(pass -> {
                    UserScope<PassProgress> userScope = user.getUserScope(passRepository.progressScopeKey());
                    int currentLevel = 0;
                    int currentExperience = 0;
                    int notCollectedRewards = 0;
                    if (userScope.hasValueLoaded()) {
                        PassProgress progress = userScope.getValueSyncSilent();
                        currentLevel = pass.getLevel(progress).getLevel();
                        currentExperience = (int) progress.getExperience();

                        Set<Integer> nonCollectedLevels = new HashSet<>();
                        for (PassReward reward : pass.getRewards()) {
                            for (Integer level : reward.getLevels()) {
                                if (level <= currentLevel) {
                                    if (!progress.hasCollectedReward(level) && nonCollectedLevels.add(level)) {
                                        notCollectedRewards++;
                                    }
                                }
                            }
                        }
                    } else if (!userScope.hasValueLoading()) {
                        userScope.loadValue();
                    }

                    return languagePack.translate(user, "pass-npc-subtitle", currentLevel, currentExperience, notCollectedRewards);
                }).orElseGet(() -> {
                    return languagePack.translate(user, "pass-npc-subtitle-empty");
                });
            }, new TimedUpdateStrategy(10L, TimeUnit.SECONDS)));
            titleHologram.spawn();

            this.npc = npc;
            this.hologram = titleHologram;

            registerPassListeners();
        }, HelperExecutors.sync());
    }

    private void registerPassListeners() {
        Events.subscribe(PassExpireEvent.class).handler(event -> {
            redrawHologram();
        });

        Events.subscribe(PassLoadEvent.class).handler(event -> {
            redrawHologram();
        });
    }

    private void redrawHologram() {
        if (this.hologram != null) {
            this.hologram.redraw();
        }
    }
}
