package tn.unishop.commande.dto;

import java.math.BigDecimal;

public record ProduitDTO(
        Integer id,
        String nom,
        String description,
        BigDecimal prix,
        String categorie,
        int stock
) {
}
