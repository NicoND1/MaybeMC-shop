package net.maybemc.shop.greeting;

import me.lucko.helper.Schedulers;
import me.lucko.helper.scheduler.HelperExecutors;
import net.maybemc.meybee.api.Meybee;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.i18n.LanguagePack;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.UserRepository;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.product.Product;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author Nico_ND1
 */
public class GreetingListener implements Listener {
    private final GreetingConfig config;
    private final LanguagePack languagePack;

    public GreetingListener(GreetingConfig config, LanguagePack languagePack) {
        this.config = config;
        this.languagePack = languagePack;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (config.getLoadDelay() > 0L) {
            Schedulers.sync().runLater(() -> {
                if (player.isOnline()) {
                    loadGreeting(player);
                }
            }, config.getLoadDelay());
        } else {
            loadGreeting(player);
        }
    }

    private void loadGreeting(Player player) {
        UserRepository userRepository = Meybee.getInstance().getProvider(UserRepository.class);
        User user = userRepository.getUser(player.getUniqueId());
        UserScope<GreetingData> userScope = user.getUserScope(GreetingData.SCOPE_KEY);

        Futures.addCallback(userScope.loadValue(), greetingData -> handleData(player, user, userScope, greetingData), HelperExecutors.sync());
    }

    private void handleData(Player player, User user, UserScope<GreetingData> userScope, GreetingData data) {
        for (GreetingConfig.Greeting greeting : config.getGreetings()) {
            if (data.greetings().stream().anyMatch(g -> g.getKey().equals(greeting.getKey()))) {
                continue;
            }

            giveGifts(player, user, greeting);

            data.greetings().add(new GreetingData.ReceivedGreeting(greeting.getKey(), new Date(), true));
            userScope.setValueAndPublish(data, PublisherType.DATABASE);
        }
    }

    private void giveGifts(Player player, User user, GreetingConfig.Greeting greeting) {
        String messagePrefix;
        if (greeting.isUniversalMessage()) {
            messagePrefix = "greeting-universal";
        } else {
            messagePrefix = "greeting-" + greeting.getKey();
        }

        if (greeting.isSendMessageHeader()) {
            player.sendMessage(languagePack.translate(user, messagePrefix + "-message"));
        }

        if (greeting.isSendMessageForGifts()) {
            if (greeting.isSummarizeGiftsToAmount()) {
                int amount = greeting.getGifts().size();
                player.sendMessage(languagePack.translate(user, messagePrefix + "-gifts-amount", amount));
            } else {
                List<String> productNames = new ArrayList<>();
                for (Product gift : greeting.getGifts()) {
                    productNames.add(gift.translateName(user));
                }

                String delimiter = languagePack.translate(user, "greeting-gifts-delimiter");
                player.sendMessage(languagePack.translate(user, messagePrefix + "-gifts", String.join(delimiter, productNames)));
            }
        }

        for (Product gift : greeting.getGifts()) {
            gift.giveTo(user);
        }

        if (greeting.getSound() != null) {
            player.playSound(player, greeting.getSound(), 1F, 1F);
        }
    }
}
