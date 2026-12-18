// Modification : Nathan — 2026-12-18 12:23 — création du contrôleur REST des comptes et cartes
package com.proxibanque.si.infrastructure.rest.compte;

import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.domain.compte.Compte;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Tag(name = "Comptes", description = "Comptes courant / épargne et cartes bancaires")
public class CompteController {

    private final GererCompteUseCase gererCompte;

    public CompteController(GererCompteUseCase gererCompte) {
        this.gererCompte = gererCompte;
    }

    @PostMapping("/clients/{clientId}/comptes/courant")
    @Operation(summary = "Ouvrir un compte courant (découvert 1 000 € par défaut)")
    public ResponseEntity<CompteResponse> ouvrirCourant(@PathVariable UUID clientId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CompteResponse.from(gererCompte.ouvrirCompteCourant(clientId)));
    }

    @PostMapping("/clients/{clientId}/comptes/epargne")
    @Operation(summary = "Ouvrir un compte épargne (taux 3 % par défaut)")
    public ResponseEntity<CompteResponse> ouvrirEpargne(@PathVariable UUID clientId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CompteResponse.from(gererCompte.ouvrirCompteEpargne(clientId)));
    }

    @GetMapping("/clients/{clientId}/comptes")
    @Operation(summary = "Lister les comptes d'un client (clôturés compris)")
    public List<CompteResponse> lister(@PathVariable UUID clientId) {
        List<CompteResponse> comptes = new ArrayList<>();
        for (Compte compte : gererCompte.listerComptes(clientId)) {
            comptes.add(CompteResponse.from(compte));
        }
        return comptes;
    }

    @PatchMapping("/comptes/{numero}/decouvert")
    @Operation(summary = "Modifier l'autorisation de découvert d'un compte courant")
    public ResponseEntity<Void> modifierDecouvert(@PathVariable String numero,
                                                  @RequestBody @Valid ModifierDecouvertRequest request) {
        gererCompte.modifierDecouvert(numero, request.decouvert());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/comptes/{numero}/cartes")
    @Operation(summary = "Associer une carte Visa Electron ou Visa Premier à un compte")
    public ResponseEntity<CarteResponse> associerCarte(@PathVariable String numero,
                                                       @RequestBody @Valid AssocierCarteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CarteResponse.from(gererCompte.associerCarte(numero, request.toCommand())));
    }
}
