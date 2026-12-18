// Modification : Nathan — 2026-12-18 11:58 — création de l'adapter JPA qui implémente CompteRepositoryPort
// Modification : Nathan — 2026-12-18 11:59 — @Transactional pour éviter la LazyInitializationException hors transaction
package com.proxibanque.si.infrastructure.persistence.jpa.compte;

import com.proxibanque.si.application.port.out.CompteRepositoryPort;
import com.proxibanque.si.domain.compte.Compte;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// @Transactional : les cartes sont chargées en LAZY et l'OSIV est désactivé,
// donc la conversion en domaine doit se faire dans une transaction (rejoint celle du service si elle existe)
@Component
@Transactional
public class JpaCompteAdapter implements CompteRepositoryPort {

    private final SpringDataCompteRepository repository;

    public JpaCompteAdapter(SpringDataCompteRepository repository) {
        this.repository = repository;
    }

    @Override
    public Compte save(Compte compte) {
        // compte déjà en base : on le met à jour, sinon on crée l'entité
        CompteEntity entity = repository.findById(compte.getNumeroCompte())
                .orElseGet(() -> CompteMapper.toNouvelleEntity(compte));
        CompteMapper.mettreAJour(entity, compte);
        return CompteMapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Compte> findByNumero(String numeroCompte) {
        return repository.findById(numeroCompte).map(CompteMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Compte> findByClientId(UUID clientId) {
        List<Compte> comptes = new ArrayList<>();
        for (CompteEntity entity : repository.findByClientId(clientId)) {
            comptes.add(CompteMapper.toDomain(entity));
        }
        return comptes;
    }
}
