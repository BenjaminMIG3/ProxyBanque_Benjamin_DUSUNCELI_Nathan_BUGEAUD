// Modification : Nathan — 2026-12-18 12:24 — création des tests MockMvc du contrôleur de virement
package com.proxibanque.si.infrastructure.rest.virement;

import com.proxibanque.si.application.port.in.EffectuerVirementUseCase;
import com.proxibanque.si.application.port.in.VirementCommand;
import com.proxibanque.si.domain.compte.SoldeInsuffisantException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VirementController.class)
class VirementControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EffectuerVirementUseCase effectuerVirement;

    private static final String VIREMENT_JSON = """
            { "numeroCompteSource": "11111111111", "numeroCompteDestination": "22222222222", "montant": 200 }
            """;

    @Test
    void unVirementRenvoie204() throws Exception {
        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content(VIREMENT_JSON))
                .andExpect(status().isNoContent());

        verify(effectuerVirement).effectuerVirement(
                new VirementCommand("11111111111", "22222222222", new BigDecimal("200")));
    }

    @Test
    void soldeInsuffisantRenvoie422() throws Exception {
        willThrow(new SoldeInsuffisantException("11111111111", new BigDecimal("200")))
                .given(effectuerVirement).effectuerVirement(any());

        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content(VIREMENT_JSON))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Solde insuffisant sur le compte 11111111111 pour un débit de 200"));
    }

    @Test
    void unMontantNegatifRenvoie400() throws Exception {
        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "numeroCompteSource": "11111111111", "numeroCompteDestination": "22222222222", "montant": -5 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.montant").value("Le montant doit être positif"));
    }

    @Test
    void virementSurLeMemeCompteRenvoie400() throws Exception {
        willThrow(new IllegalArgumentException("Le compte source et le compte destination sont identiques"))
                .given(effectuerVirement).effectuerVirement(any());

        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content(VIREMENT_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unJsonIllisibleRenvoie400() throws Exception {
        mvc.perform(post("/api/virements").contentType(MediaType.APPLICATION_JSON).content("{ pas du json"))
                .andExpect(status().isBadRequest());
    }
}
