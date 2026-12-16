package tn.unishop.dto;

import tn.unishop.model.Commande;
import tn.unishop.model.LigneCommande;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CommandeResponse(
        Integer commandeId,
        String nomClient,
        String emailClient,
        Integer produitId,
        String nomProduit,
        int quantite,
        BigDecimal prixUnitaire,
        BigDecimal montantTotal,
        String statut,
        LocalDateTime dateCommande
) {
    public static CommandeResponse from(Commande c) {
        LigneCommande ligne = c.getLignes().isEmpty() ? null : c.getLignes().get(0);
        return new CommandeResponse(
                c.getId(),
                c.getClient().getNom(),
                c.getClient().getEmail(),
                ligne != null ? ligne.getProduit().getId() : null,
                ligne != null ? ligne.getProduit().getNom() : null,
                ligne != null ? ligne.getQuantite() : 0,
                ligne != null ? ligne.getPrixUnitaire() : BigDecimal.ZERO,
                c.getMontantTotal(),
                c.getStatut(),
                c.getDateCommande()
        );
    }
}
