package tn.unishop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unishop.model.Produit;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Integer> {
    List<Produit> findAllByOrderByNomAsc();
    List<Produit> findByNomContainingIgnoreCaseOrCategorieContainingIgnoreCaseOrderByNomAsc(String nom, String categorie);
}
