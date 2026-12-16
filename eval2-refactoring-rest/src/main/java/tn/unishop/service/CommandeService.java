package tn.unishop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.dto.CommandeResponse;
import tn.unishop.exception.ResourceNotFoundException;
import tn.unishop.exception.StockInsuffisantException;
import tn.unishop.model.Client;
import tn.unishop.model.Commande;
import tn.unishop.model.LigneCommande;
import tn.unishop.model.Produit;
import tn.unishop.repository.ClientRepository;
import tn.unishop.repository.CommandeRepository;
import tn.unishop.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CommandeService {
    private final ProduitRepository produitRepository;
    private final ClientRepository clientRepository;
    private final CommandeRepository commandeRepository;

    public CommandeService(ProduitRepository produitRepository,
                           ClientRepository clientRepository,
                           CommandeRepository commandeRepository) {
        this.produitRepository = produitRepository;
        this.clientRepository = clientRepository;
        this.commandeRepository = commandeRepository;
    }

    @Transactional
    public CommandeResponse enregistrer(CommandeRequest request) {
        Produit produit = produitRepository.findById(request.produitId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + request.produitId()));

        if (produit.getStock() < request.quantite()) {
            throw new StockInsuffisantException("Stock insuffisant pour la quantité demandée.");
        }

        Client client = clientRepository.save(new Client(request.nom().trim(), request.email().trim()));
        BigDecimal total = produit.getPrix().multiply(BigDecimal.valueOf(request.quantite()));

        Commande commande = new Commande(client, total);
        commande.setStatut("CONFIRMEE");
        commande.ajouterLigne(new LigneCommande(produit, request.quantite(), produit.getPrix()));

        produit.setStock(produit.getStock() - request.quantite());
        produitRepository.save(produit);

        Commande saved = commandeRepository.save(commande);
        return CommandeResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CommandeResponse> lister() {
        return commandeRepository.findAll().stream()
                .map(CommandeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CommandeResponse trouverParId(Integer id) {
        return commandeRepository.findById(id)
                .map(CommandeResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }
}
