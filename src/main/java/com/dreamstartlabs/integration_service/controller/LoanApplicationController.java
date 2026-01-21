package com.dreamstartlabs.integration_service.controller;

import com.dreamstartlabs.integration_service.utils.TokenUtil;
import io.camunda.client.CamundaClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/loan-request")
public class LoanApplicationController {
    private final CamundaClient camundaClient;
    private final TokenUtil tokenUtil;

    public LoanApplicationController(CamundaClient camundaClient, TokenUtil tokenUtil) {
        this.camundaClient = camundaClient;
        this.tokenUtil = tokenUtil;
    }

    @PreAuthorize("hasRole('FieldOfficer')")
    @PostMapping("/initiate")
    public ResponseEntity<Map<String, Object>> initiate(@RequestBody Map<String, Object> payload) {

        Map<String, Object> input = new HashMap<>(payload);
        var event = camundaClient
                .newCreateInstanceCommand()
                .bpmnProcessId("loan_request_demo")
                .latestVersion()
                .variables(input)
                .send()
                .join();

        long processInstanceKey = event.getProcessInstanceKey();
        camundaClient
                .newSetVariablesCommand(processInstanceKey)
                .variables(Map.of("processInstanceKey", processInstanceKey))
                .local(false)
                .send()
                .join();

        return ResponseEntity.ok(Map.of("processInstanceKey", processInstanceKey));
    }

    @PreAuthorize("hasRole('LoanOfficer')")
    @PostMapping("/task/assign/{processInstanceKey}")
    public ResponseEntity<Map<String, Object>> taskAssignment(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @RequestBody Map<String, Object> payload, @PathVariable String processInstanceKey) throws Exception {

        System.out.println("taskAssignment payload: " + payload + " processInstanceKey: " + processInstanceKey);
        String encryptedToken = tokenUtil.encrypt(authorizationHeader);
        Map<String, Object> variables = new HashMap<>(payload);
        variables.put("authTokenEnc", encryptedToken);
        camundaClient
                .newPublishMessageCommand()
                .messageName("lo_task_assignment")
                .correlationKey(processInstanceKey)
                .variables(variables)
                .send()
                .join();

        return ResponseEntity.ok(
                Map.of(
                        "status", "Task Assigned"
                )
        );
    }

    @PreAuthorize("hasRole('FieldOfficer')")
    @PostMapping("/task/start/{processInstanceKey}")
    public ResponseEntity<Map<String, Object>> taskStarted(@RequestBody Map<String, Object> payload, @PathVariable String processInstanceKey) {
        System.out.println("taskStarted payload: " + payload + " processInstanceKey: " + processInstanceKey);
        camundaClient
                .newPublishMessageCommand()
                .messageName("fo_task_started")
                .correlationKey(processInstanceKey)
                .variables(payload)
                .send()
                .join();

        return ResponseEntity.ok(
                Map.of(
                        "status", "Task Started"
                )
        );
    }

    @PreAuthorize("hasRole('FieldOfficer')")
    @PostMapping("/task/complete/{processInstanceKey}")
    public ResponseEntity<Map<String, Object>> taskCompleted(@RequestBody Map<String, Object> payload, @PathVariable String processInstanceKey) {
        System.out.println("taskCompleted payload: " + payload + " processInstanceKey: " + processInstanceKey);
        camundaClient
                .newPublishMessageCommand()
                .messageName("fo_task_completed")
                .correlationKey(processInstanceKey)
                .variables(payload)
                .send()
                .join();

        return ResponseEntity.ok(
                Map.of(
                        "status", "Task Completed"
                )
        );
    }

    @PreAuthorize("hasRole('LoanOfficer')")
    @PostMapping("/decision/{processInstanceKey}")
    public ResponseEntity<Void> decision(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @RequestBody Map<String, Object> payload, @PathVariable String processInstanceKey) throws Exception {
        System.out.println("decision payload: " + payload + " processInstanceKey: " + processInstanceKey);
        String encryptedToken = tokenUtil.encrypt(authorizationHeader);
        Map<String, Object> variables = new HashMap<>(payload);
        var status = payload.get("status");
        if (status != null) {
            variables.put("LO_DECISION", status);
        }
        variables.put("authTokenEnc", encryptedToken);
        camundaClient
                .newPublishMessageCommand()
                .messageName("lo_decision")
                .correlationKey(processInstanceKey)
                .variables(variables)
                .send()
                .join();

        return ResponseEntity.ok().build();
    }
}
