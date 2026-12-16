package tn.unishop.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.unishop.model.Produit;
import tn.unishop.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final ProduitRepository produitRepository;

    public DataInitializer(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public void run(String... args) {
        if (produitRepository.count() == 0) {
            produitRepository.saveAll(List.of(
                    new Produit("Ordinateur portable", "Ordinateur portable pour les études et le développement.", new BigDecimal("1899.00"), "Informatique", 12),
                    new Produit("Souris sans fil", "Souris sans fil avec récepteur USB.", new BigDecimal("49.90"), "Accessoires", 40),
                    new Produit("Clavier USB", "Clavier USB AZERTY.", new BigDecimal("69.00"), "Accessoires", 25),
                    new Produit("Casque audio", "Casque audio filaire avec microphone.", new BigDecimal("119.50"), "Audio", 18)
            ));
        }
    }
}
