// Modification : Nathan — 2026-12-18 12:22 — création du gestionnaire d'erreurs global (ProblemDetail RFC 9457)
package com.proxibanque.si.infrastructure.rest;

import com.proxibanque.si.domain.agence.AgenceNonTrouveeException;
import com.proxibanque.si.domain.agence.NombreMaxClientsAtteintException;
import com.proxibanque.si.domain.carte.CarteNonTrouveException;
import com.proxibanque.si.domain.client.ClientClotureException;
import com.proxibanque.si.domain.client.ClientNonTrouveException;
import com.proxibanque.si.domain.compte.CompteClotureException;
import com.proxibanque.si.domain.compte.CompteDejaExistantException;
import com.proxibanque.si.domain.compte.CompteNonSoldeException;
import com.proxibanque.si.domain.compte.CompteNonTrouveException;
import com.proxibanque.si.domain.compte.MontantInvalideException;
import com.proxibanque.si.domain.compte.SoldeInsuffisantException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

// Traduit les exceptions métier en codes HTTP pour toute l'API
// 400 données invalides / 404 introuvable / 409 conflit / 422 règle métier / 500 le reste
// On hérite de ResponseEntityExceptionHandler pour garder les erreurs Spring de base (URL inconnue = 404, JSON illisible = 400...)
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ClientNonTrouveException.class, CompteNonTrouveException.class,
            CarteNonTrouveException.class, AgenceNonTrouveeException.class})
    ProblemDetail handleNonTrouve(RuntimeException e) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", e.getMessage());
    }

    @ExceptionHandler(CompteDejaExistantException.class)
    ProblemDetail handleConflit(RuntimeException e) {
        return probleme(HttpStatus.CONFLICT, "Conflit", e.getMessage());
    }

    @ExceptionHandler({SoldeInsuffisantException.class, MontantInvalideException.class,
            CompteClotureException.class, CompteNonSoldeException.class,
            ClientClotureException.class, NombreMaxClientsAtteintException.class})
    ProblemDetail handleRegleMetier(RuntimeException e) {
        return probleme(HttpStatus.UNPROCESSABLE_CONTENT, "Règle métier non respectée", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide", e.getMessage());
    }

    // erreur pas prévue : on la logue mais on ne montre pas le détail interne au client
    @ExceptionHandler(Exception.class)
    ProblemDetail handleInattendue(Exception e) {
        log.error("Erreur inattendue", e);
        return probleme(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne", "Une erreur inattendue est survenue.");
    }

    // @Valid qui échoue : 400 avec l'erreur de chaque champ dans "errors"
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ProblemDetail body = probleme(HttpStatus.BAD_REQUEST, "Données invalides", "Un ou plusieurs champs sont invalides.");
        body.setProperty("errors", errors);
        return ResponseEntity.badRequest().headers(headers).body(body);
    }

    private static ProblemDetail probleme(HttpStatus status, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(status, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
