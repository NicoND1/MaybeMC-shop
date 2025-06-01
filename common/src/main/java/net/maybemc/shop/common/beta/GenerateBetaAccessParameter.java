package net.maybemc.shop.common.beta;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * @author Nico_ND1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public final class GenerateBetaAccessParameter {
    private String cause;
    private UUID issuer;
    private long expiry;
    private int amount;
}
