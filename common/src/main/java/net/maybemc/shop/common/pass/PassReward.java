package net.maybemc.shop.common.pass;

import net.maybemc.shop.common.ProductData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * @author Nico_ND1
 */
public interface PassReward {
    int getId();

    @Nullable
    ProductData getProduct();

    @NotNull
    List<Integer> getLevels();
}
