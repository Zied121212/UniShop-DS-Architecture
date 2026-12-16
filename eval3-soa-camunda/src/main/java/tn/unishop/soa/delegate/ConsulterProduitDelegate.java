package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.logging.Logger;

@Component("consulterProduitDelegate")
public class ConsulterProduitDelegate implements JavaDelegate {
    private static final Logger LOGGER = Logger.getLogger(ConsulterProduitDelegate.class.getName());

    private final RestTemplate restTemplate;
    private final String unishopApiUrl;

    public ConsulterProduitDelegate(RestTemplate restTemplate,
                                    @Value("${unishop.api.url}") String unishopApiUrl) {
        this.restTemplate = restTemplate;
        this.unishopApiUrl = unishopApiUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void execute(DelegateExecution execution) {
        int produitId = ((Number) execution.getVariable("produitId")).intValue();
        int quantite = ((Number) execution.getVariable("quantite")).intValue();

        String url = unishopApiUrl + "/api/produits/" + produitId;
        try {
            Map<String, Object> produit = restTemplate.getForObject(url, Map.class);
            if (produit == null) {
                execution.setVariable("stockSuffisant", false);
                return;
            }
            String nomProduit = String.valueOf(produit.get("nom"));
            String prixUnitaire = String.valueOf(produit.get("prix"));
            int stockDisponible = ((Number) produit.get("stock")).intValue();
            boolean stockSuffisant = quantite > 0 && stockDisponible >= quantite;

            execution.setVariable("nomProduit", nomProduit);
            execution.setVariable("prixUnitaire", prixUnitaire);
            execution.setVariable("stockDisponible", stockDisponible);
            execution.setVariable("stockSuffisant", stockSuffisant);

            LOGGER.info("Consultation REST produit #" + produitId + " (" + nomProduit + ") - Stock: " + stockDisponible + ", demandé: " + quantite);
        } catch (HttpClientErrorException.NotFound e) {
            execution.setVariable("stockDisponible", 0);
            execution.setVariable("stockSuffisant", false);
            LOGGER.warning("Produit introuvable via REST : " + produitId);
        }
    }
}
