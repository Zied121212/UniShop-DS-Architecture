package tn.unishop.commande.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CommandeRequest(
        @NotBlank(message = "Le nom du client est obligatoire.")
        String nom,
        @NotBlank(message = "L'adresse e-mail est obligatoire.")
        @Email(message = "L'adresse e-mail est invalide.")
        String email,
        @NotNull(message = "L'identifiant du produit est obligatoire.")
        Integer produitId,
        @Min(value = 1, message = "La quantité doit être supérieure à zéro.")
        int quantite
) {
}
