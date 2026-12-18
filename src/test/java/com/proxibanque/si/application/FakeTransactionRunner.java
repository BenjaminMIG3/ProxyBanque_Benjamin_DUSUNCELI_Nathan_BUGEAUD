// Modification : Nathan — 2026-12-18 11:25 — création du faux TransactionRunner pour les tests
package com.proxibanque.si.application;

import com.proxibanque.si.application.port.out.TransactionRunner;

import java.util.function.Supplier;

// Faux TransactionRunner pour les tests : il exécute juste le code, sans vraie transaction
public class FakeTransactionRunner implements TransactionRunner {

    @Override
    public <T> T execute(Supplier<T> work) {
        return work.get();
    }

    @Override
    public <T> T executeReadOnly(Supplier<T> work) {
        return work.get();
    }
}
