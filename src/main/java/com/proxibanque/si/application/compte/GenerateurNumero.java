// Modification : Nathan — 2026-12-18 12:18 — création : génération des numéros de compte et de carte, factorisée (avant en double dans CompteService et ClientService)
package com.proxibanque.si.application.compte;

import com.proxibanque.si.application.port.out.CompteRepositoryPort;

import java.util.Random;

public final class GenerateurNumero {

    private static final Random RANDOM = new Random();

    private GenerateurNumero() {
    }

    // 11 chiffres, on recommence si le numéro est déjà pris
    public static String numeroCompte(CompteRepositoryPort compteRepository) {
        String numero;
        do {
            numero = chiffres(11);
        } while (compteRepository.findByNumero(numero).isPresent());
        return numero;
    }

    public static String numeroCarte() {
        return chiffres(16);
    }

    private static String chiffres(int nombre) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nombre; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
