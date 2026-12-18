// Modification : Nathan — 2026-12-18 11:58 — création de l'implémentation Spring de TransactionRunner (TransactionTemplate)
package com.proxibanque.si.infrastructure.persistence;

import com.proxibanque.si.application.port.out.TransactionRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

// Comme coffee-hexa : les services restent sans @Transactional, c'est ici que Spring ouvre la transaction
// une RuntimeException dans work -> rollback automatique
@Component
public class SpringTransactionRunner implements TransactionRunner {

    private final TransactionTemplate readWrite;
    private final TransactionTemplate readOnly;

    public SpringTransactionRunner(PlatformTransactionManager transactionManager) {
        readWrite = new TransactionTemplate(transactionManager);
        readOnly = new TransactionTemplate(transactionManager);
        readOnly.setReadOnly(true);
    }

    @Override
    public <T> T execute(Supplier<T> work) {
        return readWrite.execute(status -> work.get());
    }

    @Override
    public <T> T executeReadOnly(Supplier<T> work) {
        return readOnly.execute(status -> work.get());
    }
}
