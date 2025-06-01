package net.maybemc.shop.common.beta;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
public final class BetaAccess {
    public static final int TOKEN_LENGTH = 6;

    private int id;
    private String token;
    private String cause;
    private UUID issuer;
    private UUID claimer;
    private long timeCreated;
    private long expiry;

    public BetaAccess(int id, String token, String cause, UUID issuer, long timeCreated, long expiry) {
        this(id, token, cause, issuer, null, timeCreated, expiry);
    }

    public boolean isExpired() {
        return this.expiry < System.currentTimeMillis();
    }

    public long getTimeLeft() {
        return this.expiry - System.currentTimeMillis();
    }
}
