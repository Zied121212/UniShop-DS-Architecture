package tn.unishop.dto;

import tn.unishop.model.Produit;
import java.math.BigDecimal;

public record ProduitResponse(
        Integer id,
        String nom,
        String description,
        BigDecimal prix,
        String categorie,
        int stock
) {
    public static ProduitResponse from(Produit p) {
        return new ProduitResponse(p.getId(), p.getNom(), p.getDescription(), p.getPrix(), p.getCategorie(), p.getStock());
    }
}
