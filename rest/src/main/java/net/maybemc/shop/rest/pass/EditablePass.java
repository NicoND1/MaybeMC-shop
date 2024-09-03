package net.maybemc.shop.rest.pass;

import lombok.Getter;
import lombok.Setter;
import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassLevel;
import net.maybemc.shop.common.pass.PassReward;

import java.util.Date;
import java.util.List;

/**
 * @author Nico_ND1
 */
@Getter
@Setter
public class EditablePass implements Pass {
    private int id;
    private String name;
    private Date startTime;
    private Date endTime;
    private List<PassLevel> levels;
    private List<PassReward> rewards;
}
