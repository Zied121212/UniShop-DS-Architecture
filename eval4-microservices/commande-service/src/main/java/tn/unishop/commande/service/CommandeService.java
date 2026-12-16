package tn.unishop.commande.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import tn.unishop.commande.dto.CommandeRequest;
import tn.unishop.commande.dto.ProduitDTO;
import tn.unishop.commande.model.Commande;
import tn.unishop.commande.repository.CommandeRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CommandeService {
    private final CommandeRepository repository;
    private final RestTemplate restTemplate;
    private final String catalogueUrl;

    public CommandeService(CommandeRepository repository,
                           RestTemplate restTemplate,
                           @Value("${catalogue.service.url}") String catalogueUrl) {
        this.repository = repository;
        this.restTemplate = restTemplate;
        this.catalogueUrl = catalogueUrl;
    }

    public Commande creerCommande(CommandeRequest req) {
        ProduitDTO produit;
        try {
            produit = restTemplate.getForObject(catalogueUrl + "/api/produits/" + req.produitId(), ProduitDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + req.produitId());
        }
        if (produit == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + req.produitId());
        }

        try {
            restTemplate.exchange(
                    catalogueUrl + "/api/produits/" + req.produitId() + "/stock/decrement?quantite=" + req.quantite(),
                    HttpMethod.PUT,
                    null,
                    ProduitDTO.class
            );
        } catch (HttpClientErrorException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant pour la quantité demandée.");
        }

        BigDecimal total = produit.prix().multiply(BigDecimal.valueOf(req.quantite()));
        Commande commande = new Commande(
                req.nom().trim(),
                req.email().trim(),
                produit.id(),
                produit.nom(),
                req.quantite(),
                produit.prix(),
                total
        );
        return repository.save(commande);
    }

    public List<Commande> lister() {
        return repository.findAll();
    }

    public Commande trouverParId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable : " + id));
    }
}
