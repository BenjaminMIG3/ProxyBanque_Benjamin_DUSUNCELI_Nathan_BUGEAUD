// Modification : Nathan — 2026-12-18 11:23 — création du port de transaction
// Modification : Nathan — 2026-12-18 11:30 — commentaires évidents retirés (AGENTS.md)
package com.proxibanque.si.application.port.out;

import java.util.function.Supplier;

// Pour faire des transactions sans mettre @Transactional dans les services (comme coffee-hexa)
// L'implémentation Spring (TransactionTemplate) ira dans infrastructure
public interface TransactionRunner {

    <T> T execute(Supplier<T> work);

    <T> T executeReadOnly(Supplier<T> work);

    default void run(Runnable work) {
        execute(() -> {
            work.run();
            return null;
        });
    }
}
