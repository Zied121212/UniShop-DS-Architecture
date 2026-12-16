package tn.unishop.soa;

import org.camunda.bpm.engine.HistoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest
@ActiveProfiles("test")
class UniShopOrchestrationTest {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private RestTemplate restTemplate;

    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void processusCommandeNominalAvecStockSuffisant() {
        mockServer.expect(requestTo("http://localhost:8081/api/produits/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":1,"nom":"Ordinateur portable","prix":1899.00,"categorie":"Informatique","stock":12}
                        """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8081/api/commandes"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"commandeId":101,"nomClient":"Zyed Baklouti","montantTotal":3798.00,"statut":"CONFIRMEE"}
                        """, MediaType.APPLICATION_JSON));

        ProcessInstance instance = runtimeService.startProcessInstanceByKey("unishop-commande", Map.of(
                "produitId", 1,
                "nom", "Zyed Baklouti",
                "email", "zyed@unishop.tn",
                "quantite", 2
        ));

        Task task = taskService.createTaskQuery()
                .processInstanceId(instance.getId())
                .singleResult();
        assertThat(task).isNotNull();
        assertThat(task.getName()).isEqualTo("Valider la commande");
        assertThat(task.getAssignee()).isEqualTo("demo");

        taskService.complete(task.getId());

        var historic = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(instance.getId())
                .singleResult();
        assertThat(historic.getEndTime()).isNotNull();

        var commandeIdVar = historyService.createHistoricVariableInstanceQuery()
                .processInstanceId(instance.getId())
                .variableName("commandeId")
                .singleResult();
        assertThat(commandeIdVar.getValue()).isEqualTo(101);

        mockServer.verify();
    }

    @Test
    void processusCommandeRefuseSiStockInsuffisant() {
        mockServer.expect(requestTo("http://localhost:8081/api/produits/2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":2,"nom":"Souris sans fil","prix":49.90,"categorie":"Accessoires","stock":1}
                        """, MediaType.APPLICATION_JSON));

        ProcessInstance instance = runtimeService.startProcessInstanceByKey("unishop-commande", Map.of(
                "produitId", 2,
                "nom", "Client Test",
                "email", "client@unishop.tn",
                "quantite", 5
        ));

        assertThat(taskService.createTaskQuery().processInstanceId(instance.getId()).count()).isZero();

        var statutVar = historyService.createHistoricVariableInstanceQuery()
                .processInstanceId(instance.getId())
                .variableName("statut")
                .singleResult();
        assertThat(statutVar.getValue()).isEqualTo("REFUSEE_STOCK_INSUFFISANT");

        mockServer.verify();
    }
}
