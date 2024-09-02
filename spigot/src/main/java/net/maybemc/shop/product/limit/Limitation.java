package net.maybemc.shop.product.limit;

import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
public record Limitation(String key, long cooldown, TimeUnit cooldownUnit) {
}
