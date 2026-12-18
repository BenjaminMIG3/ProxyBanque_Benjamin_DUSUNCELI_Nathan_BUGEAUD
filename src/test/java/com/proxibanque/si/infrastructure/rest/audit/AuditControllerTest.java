// Modification : Nathan — 2026-12-18 12:24 — création des tests MockMvc du contrôleur d'audit
package com.proxibanque.si.infrastructure.rest.audit;

import com.proxibanque.si.application.port.in.AuditerAgenceUseCase;
import com.proxibanque.si.domain.audit.AnomalieAudit;
import com.proxibanque.si.domain.audit.RapportAudit;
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

@WebMvcTest(AuditController.class)
class AuditControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuditerAgenceUseCase auditerAgence;

    @Test
    void auditRenvoieLesAnomalies() throws Exception {
        RapportAudit rapport = new RapportAudit();
        rapport.ajouterAnomalie(new AnomalieAudit("11111111111", new BigDecimal("-6000"), RapportAudit.SEUIL_PARTICULIER));
        given(auditerAgence.auditerAgence()).willReturn(rapport);

        mvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conforme").value(false))
                .andExpect(jsonPath("$.anomalies[0].numeroCompte").value("11111111111"))
                .andExpect(jsonPath("$.anomalies[0].seuil").value(5000));
    }

    @Test
    void auditConforme() throws Exception {
        given(auditerAgence.auditerAgence()).willReturn(new RapportAudit());

        mvc.perform(get("/api/audit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conforme").value(true))
                .andExpect(jsonPath("$.anomalies").isEmpty());
    }
}
