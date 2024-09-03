package net.maybemc.shop.rest.pass;

import net.maybemc.shop.common.pass.Pass;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Nico_ND1
 */
@RestController
@RequestMapping("/api/v1/pass")
public final class PassController {
    private final PassService service;

    @Autowired
    public PassController(PassService service) {
        this.service = service;
    }

    @GetMapping("/current")
    public ResponseEntity<Pass> getCurrentPass() {
        return ResponseEntity.ok(this.service.getCurrentPass());
    }
}
