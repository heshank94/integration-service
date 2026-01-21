package com.dreamstartlabs.integration_service.worker;

import com.dreamstartlabs.integration_service.utils.TokenUtil;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.api.worker.JobClient;
import io.camunda.client.api.worker.JobHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * @author Heshan Karunaratne
 */
@Component
public class LoanRejectedWorker implements JobHandler {
    private static final Logger log = LoggerFactory.getLogger(LoanRejectedWorker.class);
    private final RestTemplate restTemplate;
    private final TokenUtil tokenUtil;
    private final String fieldOfficerBackendUrl;

    public LoanRejectedWorker(RestTemplate restTemplate, TokenUtil tokenUtil, @Value("${field-officer.backend.url}") String fieldOfficerBackendUrl) {
        this.restTemplate = restTemplate;
        this.tokenUtil = tokenUtil;
        this.fieldOfficerBackendUrl = fieldOfficerBackendUrl;
    }

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        Map<String, Object> vars = job.getVariablesAsMap();
        var processInstanceKey = vars.get("processInstanceKey");
        log.info("LoanRejectedWorker Started vars={}", vars);

        String encryptedToken = (String) vars.get("authTokenEnc");
        if (encryptedToken == null) {
            throw new IllegalStateException("Encrypted auth token not found");
        }
        String authToken = tokenUtil.decrypt(encryptedToken);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, authToken);

        vars.remove("authTokenEnc");
        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(vars, headers);
        String loanDecision =
                fieldOfficerBackendUrl + "/api/v1/loan-request/decision/" + processInstanceKey;

        ResponseEntity<String> response =
                restTemplate.exchange(
                        loanDecision,
                        HttpMethod.POST,
                        request,
                        String.class
                );

        log.info("LoanRejectedWorker Success body={}", response.getBody());

        client
                .newCompleteCommand(job.getKey())
                .variables(vars)
                .send()
                .join();
    }
}
