package tn.unishop.commande.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.unishop.commande.dto.CommandeRequest;
import tn.unishop.commande.model.Commande;
import tn.unishop.commande.service.CommandeService;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {
    private final CommandeService service;

    public CommandeController(CommandeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Commande creer(@Valid @RequestBody CommandeRequest request) {
        return service.creerCommande(request);
    }

    @GetMapping
    public List<Commande> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public Commande detail(@PathVariable Integer id) {
        return service.trouverParId(id);
    }
}
