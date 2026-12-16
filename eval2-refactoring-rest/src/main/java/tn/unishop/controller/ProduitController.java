package tn.unishop.controller;

import org.springframework.web.bind.annotation.*;
import tn.unishop.dto.ProduitResponse;
import tn.unishop.service.CatalogueService;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {
    private final CatalogueService catalogueService;

    public ProduitController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping
    public List<ProduitResponse> lister(@RequestParam(value = "q", required = false) String q) {
        return q == null ? catalogueService.lister() : catalogueService.rechercher(q);
    }

    @GetMapping("/recherche")
    public List<ProduitResponse> rechercher(@RequestParam(value = "q", defaultValue = "") String q) {
        return catalogueService.rechercher(q);
    }

    @GetMapping("/{id}")
    public ProduitResponse detail(@PathVariable Integer id) {
        return catalogueService.trouverParId(id);
    }
}
