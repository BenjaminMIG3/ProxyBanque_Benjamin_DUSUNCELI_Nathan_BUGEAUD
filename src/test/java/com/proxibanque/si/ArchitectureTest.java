// Modification : Nathan — 2026-12-18 12:12 — création du test d'architecture hexagonale (domaine et application sans framework)
package com.proxibanque.si;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

// Vérifie automatiquement la règle de l'hexagone : domain et application ne dépendent d'aucun framework
class ArchitectureTest {

    private static final Path SOURCES = Path.of("src/main/java/com/proxibanque/si");
    private static final List<String> IMPORTS_INTERDITS = List.of(
            "import org.springframework", "import jakarta.persistence", "import com.fasterxml.jackson", "import jakarta.validation");

    private List<String> violations(String couche) throws IOException {
        List<String> violations = new ArrayList<>();
        try (Stream<Path> fichiers = Files.walk(SOURCES.resolve(couche))) {
            for (Path fichier : fichiers.filter(f -> f.toString().endsWith(".java")).toList()) {
                for (String ligne : Files.readAllLines(fichier)) {
                    for (String interdit : IMPORTS_INTERDITS) {
                        if (ligne.startsWith(interdit)) {
                            violations.add(fichier.getFileName() + " : " + ligne);
                        }
                    }
                }
            }
        }
        return violations;
    }

    @Test
    void leDomaineNImporteAucunFramework() throws IOException {
        assertThat(violations("domain")).isEmpty();
    }

    @Test
    void lApplicationNImporteAucunFramework() throws IOException {
        assertThat(violations("application")).isEmpty();
    }
}
