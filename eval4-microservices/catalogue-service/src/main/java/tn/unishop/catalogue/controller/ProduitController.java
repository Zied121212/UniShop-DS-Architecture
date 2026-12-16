package tn.unishop.catalogue.controller;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.unishop.catalogue.model.Produit;
import tn.unishop.catalogue.repository.ProduitRepository;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {
    private final ProduitRepository repository;

    public ProduitController(ProduitRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Produit> lister(@RequestParam(value = "q", required = false) String q) {
        if (q == null || q.isBlank()) {
            return repository.findAllByOrderByNomAsc();
        }
        String terme = q.trim();
        return repository.findByNomContainingIgnoreCaseOrCategorieContainingIgnoreCaseOrderByNomAsc(terme, terme);
    }

    @GetMapping("/{id}")
    public Produit trouverParId(@PathVariable Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + id));
    }

    @PutMapping("/{id}/stock/decrement")
    @Transactional
    public Produit decrementerStock(@PathVariable Integer id, @RequestParam int quantite) {
        if (quantite < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être supérieure à zéro.");
        }
        Produit produit = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + id));
        if (produit.getStock() < quantite) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant pour la quantité demandée.");
        }
        produit.setStock(produit.getStock() - quantite);
        return repository.save(produit);
    }
}
