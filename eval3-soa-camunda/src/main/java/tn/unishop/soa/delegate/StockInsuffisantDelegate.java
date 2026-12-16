package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component("stockInsuffisantDelegate")
public class StockInsuffisantDelegate implements JavaDelegate {
    private static final Logger LOGGER = Logger.getLogger("UniShop-Orchestration");

    @Override
    public void execute(DelegateExecution execution) {
        execution.setVariable("statut", "REFUSEE_STOCK_INSUFFISANT");
        LOGGER.warning("Commande refusée pour le produit #" + execution.getVariable("produitId")
                + " : stock disponible (" + execution.getVariable("stockDisponible")
                + ") insuffisant pour quantité " + execution.getVariable("quantite"));
    }
}
