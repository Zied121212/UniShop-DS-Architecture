package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.logging.Logger;

@Component("creerCommandeDelegate")
public class CreerCommandeDelegate implements JavaDelegate {
    private static final Logger LOGGER = Logger.getLogger(CreerCommandeDelegate.class.getName());

    private final RestTemplate restTemplate;
    private final String unishopApiUrl;

    public CreerCommandeDelegate(RestTemplate restTemplate,
                                 @Value("${unishop.api.url}") String unishopApiUrl) {
        this.restTemplate = restTemplate;
        this.unishopApiUrl = unishopApiUrl;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void execute(DelegateExecution execution) {
        Map<String, Object> payload = Map.of(
                "nom", String.valueOf(execution.getVariable("nom")),
                "email", String.valueOf(execution.getVariable("email")),
                "produitId", ((Number) execution.getVariable("produitId")).intValue(),
                "quantite", ((Number) execution.getVariable("quantite")).intValue()
        );

        String url = unishopApiUrl + "/api/commandes";
        ResponseEntity<Map> response = restTemplate.postForEntity(url, payload, Map.class);
        Map<String, Object> body = response.getBody();
        if (body != null) {
            execution.setVariable("commandeId", body.get("commandeId"));
            execution.setVariable("montantTotal", String.valueOf(body.get("montantTotal")));
            execution.setVariable("statut", String.valueOf(body.get("statut")));
            LOGGER.info("Commande créée via REST : #" + body.get("commandeId") + " | Montant = " + body.get("montantTotal"));
        }
    }
}
