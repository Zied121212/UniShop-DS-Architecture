package tn.unishop.commande.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unishop.commande.model.Commande;

public interface CommandeRepository extends JpaRepository<Commande, Integer> {
}
