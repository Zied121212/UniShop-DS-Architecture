package tn.unishop.commande.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Commande")
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nomClient;

    @Column(nullable = false, length = 180)
    private String emailClient;

    @Column(nullable = false)
    private Integer produitId;

    @Column(nullable = false, length = 120)
    private String nomProduit;

    @Column(nullable = false)
    private int quantite;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    @Column(nullable = false, length = 30)
    private String statut = "CONFIRMEE";

    @Column(nullable = false)
    private LocalDateTime dateCommande = LocalDateTime.now();

    public Commande() { }

    public Commande(String nomClient, String emailClient, Integer produitId, String nomProduit,
                    int quantite, BigDecimal prixUnitaire, BigDecimal montantTotal) {
        this.nomClient = nomClient;
        this.emailClient = emailClient;
        this.produitId = produitId;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = montantTotal;
    }

    public Integer getId() { return id; }
    public String getNomClient() { return nomClient; }
    public String getEmailClient() { return emailClient; }
    public Integer getProduitId() { return produitId; }
    public String getNomProduit() { return nomProduit; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public String getStatut() { return statut; }
    public LocalDateTime getDateCommande() { return dateCommande; }
}
