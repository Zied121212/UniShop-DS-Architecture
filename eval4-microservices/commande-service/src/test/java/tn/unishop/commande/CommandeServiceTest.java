package tn.unishop.commande;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import tn.unishop.commande.dto.CommandeRequest;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CommandeServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestTemplate restTemplate;

    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void creerCommandeAppelleCatalogueEtPersisteLocalement() throws Exception {
        mockServer.expect(requestTo("http://localhost:8082/api/produits/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":1,"nom":"Ordinateur portable","description":"PC","prix":1899.00,"categorie":"Informatique","stock":12}
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8082/api/produits/1/stock/decrement?quantite=2"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess("""
                        {"id":1,"nom":"Ordinateur portable","description":"PC","prix":1899.00,"categorie":"Informatique","stock":10}
                        """, MediaType.APPLICATION_JSON));

        CommandeRequest req = new CommandeRequest("Zyed Baklouti", "zyed@unishop.tn", 1, 2);
        mockMvc.perform(post("/api/commandes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.montantTotal", is(3798.00)))
                .andExpect(jsonPath("$.statut", is("CONFIRMEE")));

        mockServer.verify();
    }

    @Test
    void creerCommandeStockInsuffisantRetourne409() throws Exception {
        mockServer.expect(requestTo("http://localhost:8082/api/produits/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":1,"nom":"Ordinateur portable","description":"PC","prix":1899.00,"categorie":"Informatique","stock":1}
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8082/api/produits/1/stock/decrement?quantite=5"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        CommandeRequest req = new CommandeRequest("Client", "client@unishop.tn", 1, 5);
        mockMvc.perform(post("/api/commandes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());

        mockServer.verify();
    }
}
