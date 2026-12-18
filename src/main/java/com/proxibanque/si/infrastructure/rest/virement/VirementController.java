// Modification : Nathan — 2026-12-18 12:23 — création du contrôleur REST des virements
package com.proxibanque.si.infrastructure.rest.virement;

import com.proxibanque.si.application.port.in.EffectuerVirementUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/virements")
@Tag(name = "Virements", description = "Virement compte à compte")
public class VirementController {

    private final EffectuerVirementUseCase effectuerVirement;

    public VirementController(EffectuerVirementUseCase effectuerVirement) {
        this.effectuerVirement = effectuerVirement;
    }

    @PostMapping
    @Operation(summary = "Effectuer un virement (tout ou rien : refusé si solde ou découvert insuffisant)")
    public ResponseEntity<Void> effectuer(@RequestBody @Valid VirementRequest request) {
        effectuerVirement.effectuerVirement(request.toCommand());
        return ResponseEntity.noContent().build();
    }
}
