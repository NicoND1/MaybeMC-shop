package net.maybemc.shop.greeting;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.maybemc.meybee.api.user.scope.UserScopeKey;

import java.util.Date;
import java.util.List;

/**
 * @author Nico_ND1
 */
public record GreetingData(List<ReceivedGreeting> greetings) {
    public static final UserScopeKey<GreetingData> SCOPE_KEY = UserScopeKey.createKey("greeting", GreetingData.class, new GreetingPublisher());

    public List<ReceivedGreeting> dirtyGreetings() {
        return greetings().stream().filter(ReceivedGreeting::isDirty).toList();
    }

    @AllArgsConstructor
    @Data
    public static class ReceivedGreeting {
        private String key;
        private Date time;
        private boolean dirty;
    }
}
