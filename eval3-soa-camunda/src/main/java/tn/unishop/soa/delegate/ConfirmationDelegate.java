package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component("confirmationDelegate")
public class ConfirmationDelegate implements JavaDelegate {
    private static final Logger LOGGER = Logger.getLogger("UniShop-Orchestration");

    @Override
    public void execute(DelegateExecution execution) {
        Object commandeId = execution.getVariable("commandeId");
        Object nom = execution.getVariable("nom");
        Object nomProduit = execution.getVariable("nomProduit");
        Object montantTotal = execution.getVariable("montantTotal");
        LOGGER.info("Commande #" + commandeId + " confirmée pour " + nom
                + " | Produit: " + nomProduit + " | Total: " + montantTotal + " TND");
    }
}
