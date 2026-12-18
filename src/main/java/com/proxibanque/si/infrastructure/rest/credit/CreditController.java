// Modification : Nathan — 2026-12-18 12:23 — création du contrôleur REST des simulations de crédit
package com.proxibanque.si.infrastructure.rest.credit;

import com.proxibanque.si.application.port.in.SimulerCreditUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/credits")
@Tag(name = "Crédits", description = "Simulation de crédit consommation (19 %) et immobilier (4 %)")
public class CreditController {

    private final SimulerCreditUseCase simulerCredit;

    public CreditController(SimulerCreditUseCase simulerCredit) {
        this.simulerCredit = simulerCredit;
    }

    @PostMapping("/simulation")
    @Operation(summary = "Simuler un crédit (mensualité et coût total, rien n'est enregistré)")
    public SimulationCreditResponse simuler(@RequestBody @Valid SimulationCreditRequest request) {
        return SimulationCreditResponse.from(simulerCredit.simulerCredit(request.toCommand()));
    }
}
