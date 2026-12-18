// Modification : Nathan — 2026-12-18 12:22 — création du contrôleur REST de l'audit
package com.proxibanque.si.infrastructure.rest.audit;

import com.proxibanque.si.application.port.in.AuditerAgenceUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
@Tag(name = "Audit", description = "Audit des comptes de l'agence")
public class AuditController {

    private final AuditerAgenceUseCase auditerAgence;

    public AuditController(AuditerAgenceUseCase auditerAgence) {
        this.auditerAgence = auditerAgence;
    }

    @GetMapping
    @Operation(summary = "Auditer l'agence (découvert au-delà de 5 000 € particulier / 50 000 € entreprise)")
    public RapportAuditResponse auditer() {
        return RapportAuditResponse.from(auditerAgence.auditerAgence());
    }
}
