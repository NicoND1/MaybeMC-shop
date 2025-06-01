package net.maybemc.shop.proxy;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.maybemc.meybee.api.i18n.DurationTranslator;
import net.maybemc.meybee.api.json.Config;

/**
 * @author Nico_ND1
 */
@Config(filePath = "*/shop")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ShopConfig {
    private boolean betaLogin;
    private DurationTranslator betaLoginDurationTranslator;
    private String restEndpoint;
}
