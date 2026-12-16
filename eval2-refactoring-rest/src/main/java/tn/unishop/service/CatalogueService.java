package tn.unishop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.dto.ProduitResponse;
import tn.unishop.exception.ResourceNotFoundException;
import tn.unishop.repository.ProduitRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogueService {
    private final ProduitRepository produitRepository;

    public CatalogueService(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    public List<ProduitResponse> lister() {
        return produitRepository.findAllByOrderByNomAsc().stream()
                .map(ProduitResponse::from)
                .toList();
    }

    public List<ProduitResponse> rechercher(String terme) {
        String q = terme == null ? "" : terme.trim();
        if (q.isEmpty()) {
            return lister();
        }
        return produitRepository.findByNomContainingIgnoreCaseOrCategorieContainingIgnoreCaseOrderByNomAsc(q, q).stream()
                .map(ProduitResponse::from)
                .toList();
    }

    public ProduitResponse trouverParId(Integer id) {
        return produitRepository.findById(id)
                .map(ProduitResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
    }
}
