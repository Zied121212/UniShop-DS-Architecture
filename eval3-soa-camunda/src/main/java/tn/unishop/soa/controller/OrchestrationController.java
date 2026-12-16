package tn.unishop.soa.controller;

import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/soa")
public class OrchestrationController {
    private final RuntimeService runtimeService;

    public OrchestrationController(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    @PostMapping("/commandes")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> demarrerProcessusCommande(@RequestBody Map<String, Object> variables) {
        ProcessInstance instance = runtimeService.startProcessInstanceByKey("unishop-commande", variables);
        return Map.of(
                "processInstanceId", instance.getId(),
                "processDefinitionId", instance.getProcessDefinitionId(),
                "ended", instance.isEnded()
        );
    }
}
