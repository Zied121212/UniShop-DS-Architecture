package tn.unishop.catalogue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogueServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listerEtDecrementerStock() throws Exception {
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(put("/api/produits/1/stock/decrement").param("quantite", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(10)));

        mockMvc.perform(put("/api/produits/1/stock/decrement").param("quantite", "999"))
                .andExpect(status().isConflict());
    }
}
