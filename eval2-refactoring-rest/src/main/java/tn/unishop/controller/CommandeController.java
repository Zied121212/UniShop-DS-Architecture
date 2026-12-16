package tn.unishop.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.dto.CommandeResponse;
import tn.unishop.service.CommandeService;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {
    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeResponse passerCommande(@Valid @RequestBody CommandeRequest request) {
        return commandeService.enregistrer(request);
    }

    @GetMapping
    public List<CommandeResponse> lister() {
        return commandeService.lister();
    }

    @GetMapping("/{id}")
    public CommandeResponse detail(@PathVariable Integer id) {
        return commandeService.trouverParId(id);
    }
}
