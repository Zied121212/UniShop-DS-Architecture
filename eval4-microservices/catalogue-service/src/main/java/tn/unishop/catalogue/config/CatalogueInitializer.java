package tn.unishop.catalogue.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.unishop.catalogue.model.Produit;
import tn.unishop.catalogue.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CatalogueInitializer implements CommandLineRunner {
    private final ProduitRepository repository;

    public CatalogueInitializer(ProduitRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    new Produit("Ordinateur portable", "Ordinateur portable pour les études et le développement.", new BigDecimal("1899.00"), "Informatique", 12),
                    new Produit("Souris sans fil", "Souris sans fil avec récepteur USB.", new BigDecimal("49.90"), "Accessoires", 40),
                    new Produit("Clavier USB", "Clavier USB AZERTY.", new BigDecimal("69.00"), "Accessoires", 25),
                    new Produit("Casque audio", "Casque audio filaire avec microphone.", new BigDecimal("119.50"), "Audio", 18)
            ));
        }
    }
}
