// Modification : Nathan — 2026-12-18 12:24 — création des tests MockMvc du contrôleur de crédit
package com.proxibanque.si.infrastructure.rest.credit;

import com.proxibanque.si.application.port.in.SimulerCreditUseCase;
import com.proxibanque.si.domain.credit.SimulationCredit;
import com.proxibanque.si.domain.credit.TypeCredit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CreditController.class)
class CreditControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SimulerCreditUseCase simulerCredit;

    @Test
    void simulerUnCreditRenvoieLaMensualite() throws Exception {
        given(simulerCredit.simulerCredit(any()))
                .willReturn(SimulationCredit.calculer(TypeCredit.CONSOMMATION, new BigDecimal("10000"), 12));

        mvc.perform(post("/api/credits/simulation").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"typeCredit\": \"CONSOMMATION\", \"montant\": 10000, \"dureeMois\": 12 }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensualite").value(921.57))
                .andExpect(jsonPath("$.coutTotal").value(1058.84));
    }

    @Test
    void uneDureeNulleRenvoie400() throws Exception {
        mvc.perform(post("/api/credits/simulation").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"typeCredit\": \"IMMOBILIER\", \"montant\": 10000, \"dureeMois\": 0 }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dureeMois").value("La durée doit être positive"));
    }

    @Test
    void uneErreurInattendueRenvoie500SansLeDetailInterne() throws Exception {
        given(simulerCredit.simulerCredit(any())).willThrow(new IllegalStateException("détail interne"));

        mvc.perform(post("/api/credits/simulation").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"typeCredit\": \"IMMOBILIER\", \"montant\": 10000, \"dureeMois\": 12 }"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Une erreur inattendue est survenue."));
    }
}
