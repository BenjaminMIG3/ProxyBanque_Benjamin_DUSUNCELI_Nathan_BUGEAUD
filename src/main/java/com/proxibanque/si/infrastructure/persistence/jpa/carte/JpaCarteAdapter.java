// Modification : Nathan — 2026-12-18 11:58 — création de l'adapter JPA qui implémente CarteRepositoryPort
package com.proxibanque.si.infrastructure.persistence.jpa.carte;

import com.proxibanque.si.application.port.out.CarteRepositoryPort;
import com.proxibanque.si.domain.carte.CarteBancaire;
import com.proxibanque.si.domain.carte.CarteNonTrouveException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Une nouvelle carte s'enregistre avec son compte (compte.associerCarte puis save du compte) :
// ici on ne fait que relire les cartes et mettre à jour leur statut
@Component
public class JpaCarteAdapter implements CarteRepositoryPort {

    private final SpringDataCarteRepository repository;

    public JpaCarteAdapter(SpringDataCarteRepository repository) {
        this.repository = repository;
    }

    @Override
    public CarteBancaire save(CarteBancaire carte) {
        CarteBancaireEntity entity = repository.findById(carte.getNumeroCarte())
                .orElseThrow(() -> new CarteNonTrouveException(carte.getNumeroCarte()));
        entity.setStatut(carte.getStatut());
        return CarteMapper.toDomain(repository.save(entity));
    }

    @Override
    public void saveAll(List<CarteBancaire> cartes) {
        for (CarteBancaire carte : cartes) {
            save(carte);
        }
    }

    @Override
    public List<CarteBancaire> findByNumeroCompte(String numeroCompte) {
        return toDomain(repository.findByCompteNumeroCompte(numeroCompte));
    }

    @Override
    public List<CarteBancaire> findByClientId(UUID clientId) {
        return toDomain(repository.findByCompteClientId(clientId));
    }

    private List<CarteBancaire> toDomain(List<CarteBancaireEntity> entities) {
        List<CarteBancaire> cartes = new ArrayList<>();
        for (CarteBancaireEntity entity : entities) {
            cartes.add(CarteMapper.toDomain(entity));
        }
        return cartes;
    }
}
