package net.maybemc.shop.rest.pass;

import lombok.Getter;
import net.maybemc.shop.common.pass.Pass;
import org.jetbrains.annotations.Nullable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author Nico_ND1
 */
@Service
@Getter
public final class PassService {
    private @Nullable Pass currentPass;

    @Scheduled(fixedDelay = 0L, fixedRate = 1L, timeUnit = TimeUnit.MINUTES)
    public void testForNewPass() {

    }
}
