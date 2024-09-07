package net.maybemc.shop.common.pass;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Nico_ND1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public final class PassImportContext {
    private Integer targetPassId;
    private boolean includeAnyLevels;
    private SpecificRule[] levelSpecificRules;
    private boolean includeAnyRewards;
    private SpecificRule[] rewardSpecificRules;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class SpecificRule {
        private int id;
        private boolean include;
    }
}
