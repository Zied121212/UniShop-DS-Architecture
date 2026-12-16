package tn.unishop.catalogue.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.unishop.catalogue.model.Produit;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Integer> {
    List<Produit> findAllByOrderByNomAsc();
    List<Produit> findByNomContainingIgnoreCaseOrCategorieContainingIgnoreCaseOrderByNomAsc(String nom, String categorie);
}
