package tn.unishop;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.repository.ProduitRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UniShopRestIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProduitRepository produitRepository;

    @Test
    void listerEtRechercherProduits() throws Exception {
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].nom", notNullValue()));

        mockMvc.perform(get("/api/produits/recherche").param("q", "Souris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom", is("Souris sans fil")));
    }

    @Test
    void detailProduitIntrouvableRetourne404() throws Exception {
        mockMvc.perform(get("/api/produits/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void passerCommandeDecrementeLeStock() throws Exception {
        var produitAvant = produitRepository.findAll().stream()
                .filter(p -> p.getNom().equals("Clavier USB"))
                .findFirst().orElseThrow();
        int stockInitial = produitAvant.getStock();

        CommandeRequest req = new CommandeRequest("Zyed Baklouti", "zyed@unishop.tn", produitAvant.getId(), 2);

        mockMvc.perform(post("/api/commandes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.commandeId", notNullValue()))
                .andExpect(jsonPath("$.nomClient", is("Zyed Baklouti")))
                .andExpect(jsonPath("$.quantite", is(2)))
                .andExpect(jsonPath("$.statut", is("CONFIRMEE")));

        var produitApres = produitRepository.findById(produitAvant.getId()).orElseThrow();
        assertThat(produitApres.getStock()).isEqualTo(stockInitial - 2);
    }

    @Test
    void passerCommandeStockInsuffisantRetourne409() throws Exception {
        var produit = produitRepository.findAll().get(0);
        CommandeRequest req = new CommandeRequest("Client Test", "client@unishop.tn", produit.getId(), 999);

        mockMvc.perform(post("/api/commandes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void passerCommandeInvalideRetourne400() throws Exception {
        CommandeRequest req = new CommandeRequest("", "email-invalide", 1, 0);

        mockMvc.perform(post("/api/commandes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}
