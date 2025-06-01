package net.maybemc.shop.rest.beta;

import net.maybemc.shop.common.beta.BetaAccess;
import net.maybemc.shop.common.beta.GenerateBetaAccessParameter;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * @author Nico_ND1
 */
@RestController
@RequestMapping("/api/v1/beta")
@CrossOrigin(allowedHeaders = "*", originPatterns = "*", methods = {}) // TODO: actual CORS configuration
public final class BetaController {
    private final BetaService betaService;

    @Autowired
    public BetaController(BetaService betaService) {
        this.betaService = betaService;
    }

    @PostMapping("/generate")
    public List<BetaAccess> generateAccesses(@RequestBody GenerateBetaAccessParameter parameter) {
        return this.betaService.generateAccesses(parameter.getCause(), parameter.getIssuer(), parameter.getExpiry(), parameter.getAmount());
    }

    @PostMapping("/token/{token}/claim")
    public @Nullable BetaAccess claimAccess(@PathVariable String token, @RequestBody UUID claimer) {
        return this.betaService.claimAccess(token, claimer);
    }

    @PostMapping("/cause/{cause}/extend")
    public void extendAccesses(@PathVariable String cause, @RequestBody long newExpiry) {
        this.betaService.extendAccesses(cause, newExpiry);
    }

    @PostMapping("/token/{token}/extend")
    public void extendAccess(@PathVariable String token, @RequestBody long newExpiry) {
        this.betaService.extendAccess(token, newExpiry);
    }

    @GetMapping("/test/{player}")
    public @Nullable BetaAccess testAccess(@PathVariable UUID player) {
        return this.betaService.testAccess(player);
    }

    @GetMapping("/token/{token}")
    public @Nullable BetaAccess findAccess(@PathVariable String token) {
        return this.betaService.findAccess(token);
    }
}
