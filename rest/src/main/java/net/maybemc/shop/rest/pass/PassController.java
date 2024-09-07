package net.maybemc.shop.rest.pass;

import net.maybemc.shop.common.pass.Pass;
import net.maybemc.shop.common.pass.PassProgress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/v1/pass")
@CrossOrigin(allowedHeaders = "*", originPatterns = "*", methods = {})
public final class PassController {
    private final PassService service;
    private final PassProgressService progressService;

    @Autowired
    public PassController(PassService service, PassProgressService progressService) {
        this.service = service;
        this.progressService = progressService;
    }

    @GetMapping("/current")
    public ResponseEntity<Pass> getCurrentPass() {
        return ResponseEntity.ok(this.service.getCurrentPass());
    }

    @PostMapping("/create")
    public ResponseEntity<Integer> createPass(@RequestBody String name) {
        return this.service.createPass(name).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @GetMapping("/find/{id}")
    public ResponseEntity<Pass> getPassById(@PathVariable int id) {
        return this.service.getPassById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<List<Pass>> getAllPasses() {
        return ResponseEntity.ok(this.service.getAllPasses());
    }

    @GetMapping("/find/{id}/progress/{player}")
    public ResponseEntity<PassProgress> getPassProgress(@PathVariable int id, @PathVariable UUID player) {
        return ResponseEntity.ok(this.progressService.getPassProgress(id, player));
    }

    @PostMapping("/find/{id}/progress/{player}/add")
    public ResponseEntity<Void> addPassProgress(@PathVariable int id, @PathVariable UUID player, @RequestBody Double experienceToAdd) {
        if (experienceToAdd == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        this.progressService.addPassProgress(id, player, experienceToAdd);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/find/{id}/progress/{player}/reward/collect")
    public ResponseEntity<Void> collectReward(@PathVariable int id, @PathVariable UUID player, @RequestBody Integer rewardId) {
        if (rewardId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        this.progressService.collectPassReward(id, player, rewardId);
        return ResponseEntity.ok().build();
    }
}
