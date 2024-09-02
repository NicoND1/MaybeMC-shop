package net.maybemc.shop.product.limit;

import lombok.AllArgsConstructor;
import net.maybemc.meybee.api.user.scope.UserScopeKey;

import java.util.Set;

/**
 * @author Nico_ND1
 */
public class ActiveLimitations {
    public static final UserScopeKey<ActiveLimitations> SCOPE_KEY = UserScopeKey.createKey("shop-limitations", ActiveLimitations.class, new ActiveLimitationsPublisher());

    protected final Set<ActiveLimit> limitations;

    public ActiveLimitations(Set<ActiveLimit> limitations) {
        this.limitations = limitations;
    }

    public boolean isLimited(String key) {
        for (ActiveLimit activeLimit : limitations) {
            if (activeLimit.key.equals(key)) {
                if (activeLimit.endTime > System.currentTimeMillis()) {
                    return true;
                }
            }
        }
        return false;
    }

    public long getRemainingTime(String key) {
        for (ActiveLimit limitation : limitations) {
            if (limitation.key.equals(key)) {
                return limitation.endTime - System.currentTimeMillis();
            }
        }
        return -1L;
    }

    public void limit(Limitation limitation) {
        long endTime = System.currentTimeMillis() + limitation.cooldownUnit().toMillis(limitation.cooldown());
        limitations.add(new ActiveLimit(limitation.key(), endTime, true));
    }

    @AllArgsConstructor
    protected static final class ActiveLimit {
        protected final String key;
        protected final long endTime;
        protected boolean fresh;
    }
}
