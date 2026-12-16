package tn.unishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unishop.model.Commande;

public interface CommandeRepository extends JpaRepository<Commande, Integer> {
}
