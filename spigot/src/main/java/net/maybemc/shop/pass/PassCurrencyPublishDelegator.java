package net.maybemc.shop.pass;

import net.maybemc.meybee.api.future.FutureCallback;
import net.maybemc.meybee.api.future.Futures;
import net.maybemc.meybee.api.user.User;
import net.maybemc.meybee.api.user.scope.UserScope;
import net.maybemc.meybee.api.user.scope.currency.Currency;
import net.maybemc.meybee.api.user.scope.currency.CurrencyPublishDelegator;
import net.maybemc.meybee.api.user.scope.publisher.PublisherType;
import net.maybemc.shop.ShopPlugin;
import net.maybemc.shop.common.pass.PassProgress;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Level;

/**
 * @author Nico_ND1
 */
public class PassCurrencyPublishDelegator implements CurrencyPublishDelegator {
    private final String currencyKey;
    private final PassRepository repository;

    public PassCurrencyPublishDelegator(@NotNull String currencyKey, @NotNull PassRepository repository) {
        this.currencyKey = currencyKey;
        this.repository = repository;
    }

    @Override
    public void delegate(@NotNull User user, @NotNull Currency currency, int valueDiff) {
        UserScope<PassProgress> userScope = user.getUserScope(this.repository.progressScopeKey());

        Futures.addCallback(userScope.loadValue().thenCompose(passProgress -> {
            passProgress.addExperience(valueDiff);
            return userScope.publish(PublisherType.DATABASE);
        }), new FutureCallback<>() {
            @Override
            public void onSuccess(Void unused) {
            }

            @Override
            public void onFailure(@NotNull Throwable throwable) {
                ShopPlugin.LOGGER.log(Level.SEVERE, "Failed to update pass progress via currency update delegator for user " + user.getUniqueId() + " with valueDiff " + valueDiff, throwable);
            }
        });
    }

    @Override
    public boolean hasArgs(Object... objects) {
        if (objects.length == 1) {
            return this.currencyKey.equals(objects[0]);
        }
        return false;
    }
}
