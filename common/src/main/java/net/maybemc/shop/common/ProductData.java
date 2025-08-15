package net.maybemc.shop.common;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * @author Nico_ND1
 */
@Data
@NoArgsConstructor
public final class ProductData {
    private @NotNull String type;
    private @NotNull String jsonRaw;

    public ProductData(
        @NotNull String type,
        @NotNull String jsonRaw
    ) {
        this.type = type;
        this.jsonRaw = jsonRaw;
    }

    public @NotNull String type() {
        return type;
    }

    public @NotNull String jsonRaw() {
        return jsonRaw;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ProductData) obj;
        return Objects.equals(this.type, that.type) &&
            Objects.equals(this.jsonRaw, that.jsonRaw);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, jsonRaw);
    }

    @Override
    public String toString() {
        return "ProductData[" +
            "type=" + type + ", " +
            "jsonRaw=" + jsonRaw + ']';
    }

}
