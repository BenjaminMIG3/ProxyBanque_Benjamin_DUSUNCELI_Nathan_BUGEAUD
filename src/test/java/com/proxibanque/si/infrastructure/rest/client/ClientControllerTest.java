// Modification : Nathan — 2026-12-18 12:24 — création des tests MockMvc du contrôleur clients
package com.proxibanque.si.infrastructure.rest.client;

import com.proxibanque.si.application.port.in.GererClientUseCase;
import com.proxibanque.si.domain.client.Client;
import com.proxibanque.si.domain.client.ClientNonTrouveException;
import com.proxibanque.si.domain.compte.CompteNonSoldeException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private GererClientUseCase gererClient;

    private final Client client = Client.creer("Durand", "Alice", "10 rue de la Paix", "75002", "Paris", "0611223344");

    private static final String CLIENT_JSON = """
            { "conseillerId": "%s", "nom": "Durand", "prenom": "Alice", "adresse": "10 rue de la Paix",
              "codePostal": "75002", "ville": "Paris", "telephone": "0611223344" }
            """.formatted(UUID.randomUUID());

    @Test
    void creerUnClientRenvoie201AvecLocation() throws Exception {
        given(gererClient.creerClient(any())).willReturn(client);

        mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(CLIENT_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/clients/" + client.getId()))
                .andExpect(jsonPath("$.nom").value("Durand"))
                .andExpect(jsonPath("$.statut").value("ACTIF"));
    }

    @Test
    void creerUnClientInvalideRenvoie400AvecLesChamps() throws Exception {
        mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nom": "", "prenom": "Alice", "adresse": "x", "codePostal": "750", "ville": "Paris", "telephone": "06" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.conseillerId").value("Le conseiller est obligatoire"))
                .andExpect(jsonPath("$.errors.nom").value("Le nom est obligatoire"))
                .andExpect(jsonPath("$.errors.codePostal").value("Le code postal doit faire 5 chiffres"));
    }

    @Test
    void consulterUnClientInconnuRenvoie404() throws Exception {
        UUID id = UUID.randomUUID();
        given(gererClient.consulterClient(id)).willThrow(new ClientNonTrouveException(id));

        mvc.perform(get("/api/clients/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Client introuvable : " + id));
    }

    @Test
    void modifierUnClientRenvoie200() throws Exception {
        given(gererClient.modifierClient(eq(client.getId()), any())).willReturn(client);

        mvc.perform(put("/api/clients/{id}", client.getId()).contentType(MediaType.APPLICATION_JSON).content(CLIENT_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(client.getId().toString()));
    }

    @Test
    void supprimerUnClientRenvoie204() throws Exception {
        mvc.perform(delete("/api/clients/{id}", client.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void supprimerUnClientAvecUnSoldeRenvoie422() throws Exception {
        willThrow(new CompteNonSoldeException("11111111111", new BigDecimal("50")))
                .given(gererClient).supprimerClient(client.getId());

        mvc.perform(delete("/api/clients/{id}", client.getId()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Règle métier non respectée"));
    }

    @Test
    void unIdentifiantMalFormeRenvoie400() throws Exception {
        mvc.perform(get("/api/clients/pas-un-uuid"))
                .andExpect(status().isBadRequest());
    }
}
