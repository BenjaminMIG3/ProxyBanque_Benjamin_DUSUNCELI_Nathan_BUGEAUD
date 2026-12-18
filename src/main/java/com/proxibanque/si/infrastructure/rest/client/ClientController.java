// Modification : Nathan — 2026-12-18 12:22 — création du contrôleur REST des clients
package com.proxibanque.si.infrastructure.rest.client;

import com.proxibanque.si.application.port.in.GererClientUseCase;
import com.proxibanque.si.domain.client.Client;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "Gestion des clients de l'agence")
public class ClientController {

    private final GererClientUseCase gererClient;

    public ClientController(GererClientUseCase gererClient) {
        this.gererClient = gererClient;
    }

    @PostMapping
    @Operation(summary = "Créer un client (un compte courant est ouvert par défaut)")
    public ResponseEntity<ClientResponse> creer(@RequestBody @Valid CreerClientRequest request,
                                                UriComponentsBuilder uriBuilder) {
        Client client = gererClient.creerClient(request.toCommand());
        URI location = uriBuilder.path("/api/clients/{id}").buildAndExpand(client.getId()).toUri();
        return ResponseEntity.created(location).body(ClientResponse.from(client));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un client")
    public ClientResponse consulter(@PathVariable UUID id) {
        return ClientResponse.from(gererClient.consulterClient(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier les coordonnées d'un client")
    public ClientResponse modifier(@PathVariable UUID id, @RequestBody @Valid ModifierClientRequest request) {
        return ClientResponse.from(gererClient.modifierClient(id, request.toCommand()));
    }

    // pas de suppression en base : clôture logique du client et de ses comptes, cartes désactivées
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client (clôture logique, comptes clôturés et cartes désactivées)")
    public ResponseEntity<Void> supprimer(@PathVariable UUID id) {
        gererClient.supprimerClient(id);
        return ResponseEntity.noContent().build();
    }
}
