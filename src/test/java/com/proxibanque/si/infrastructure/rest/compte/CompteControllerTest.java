// Modification : Nathan — 2026-12-18 12:24 — création des tests MockMvc du contrôleur comptes et cartes
package com.proxibanque.si.infrastructure.rest.compte;

import com.proxibanque.si.application.port.in.GererCompteUseCase;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.TypeCarte;
import com.proxibanque.si.domain.client.ClientNonTrouveException;
import com.proxibanque.si.domain.compte.CompteCourant;
import com.proxibanque.si.domain.compte.CompteDejaExistantException;
import com.proxibanque.si.domain.compte.CompteEpargne;
import com.proxibanque.si.domain.compte.CompteNonTrouveException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CompteController.class)
class CompteControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private GererCompteUseCase gererCompte;

    private final UUID clientId = UUID.randomUUID();

    @Test
    void ouvrirUnCompteCourantRenvoie201() throws Exception {
        given(gererCompte.ouvrirCompteCourant(clientId)).willReturn(CompteCourant.ouvrir("11111111111", clientId));

        mvc.perform(post("/api/clients/{clientId}/comptes/courant", clientId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("COURANT"))
                .andExpect(jsonPath("$.autorisationDecouvert").value(1000))
                .andExpect(jsonPath("$.statut").value("ACTIF"));
    }

    @Test
    void unDeuxiemeCompteCourantRenvoie409() throws Exception {
        given(gererCompte.ouvrirCompteCourant(clientId)).willThrow(new CompteDejaExistantException(clientId, "compte courant"));

        mvc.perform(post("/api/clients/{clientId}/comptes/courant", clientId))
                .andExpect(status().isConflict());
    }

    @Test
    void ouvrirUnComptePourUnClientInconnuRenvoie404() throws Exception {
        given(gererCompte.ouvrirCompteEpargne(clientId)).willThrow(new ClientNonTrouveException(clientId));

        mvc.perform(post("/api/clients/{clientId}/comptes/epargne", clientId))
                .andExpect(status().isNotFound());
    }

    @Test
    void listerLesComptesDUnClient() throws Exception {
        given(gererCompte.listerComptes(clientId)).willReturn(List.of(
                CompteCourant.ouvrir("11111111111", clientId), CompteEpargne.ouvrir("22222222222", clientId)));

        mvc.perform(get("/api/clients/{clientId}/comptes", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].type").value("EPARGNE"))
                .andExpect(jsonPath("$[1].tauxRemuneration").value(0.03));
    }

    @Test
    void modifierLeDecouvertRenvoie204() throws Exception {
        mvc.perform(patch("/api/comptes/{numero}/decouvert", "11111111111").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"decouvert\": 2500 }"))
                .andExpect(status().isNoContent());

        verify(gererCompte).modifierDecouvert("11111111111", new BigDecimal("2500"));
    }

    @Test
    void unDecouvertNegatifRenvoie400() throws Exception {
        mvc.perform(patch("/api/comptes/{numero}/decouvert", "11111111111").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"decouvert\": -1 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.decouvert").value("Le découvert ne peut pas être négatif"));
    }

    @Test
    void associerUneCarteRenvoie201() throws Exception {
        given(gererCompte.associerCarte(eq("11111111111"), any()))
                .willReturn(CarteBancaire.emettre("1234567812345678", TypeCarte.VISA_PREMIER));

        mvc.perform(post("/api/comptes/{numero}/cartes", "11111111111").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"typeCarte\": \"VISA_PREMIER\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.typeCarte").value("VISA_PREMIER"))
                .andExpect(jsonPath("$.statut").value("ACTIVE"));
    }

    @Test
    void unTypeDeCarteInconnuRenvoie400() throws Exception {
        mvc.perform(post("/api/comptes/{numero}/cartes", "11111111111").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"typeCarte\": \"AMEX\" }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void associerUneCarteSurUnCompteInconnuRenvoie404() throws Exception {
        given(gererCompte.associerCarte(eq("00000000000"), any())).willThrow(new CompteNonTrouveException("00000000000"));

        mvc.perform(post("/api/comptes/{numero}/cartes", "00000000000").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"typeCarte\": \"VISA_ELECTRON\" }"))
                .andExpect(status().isNotFound());
    }
}
