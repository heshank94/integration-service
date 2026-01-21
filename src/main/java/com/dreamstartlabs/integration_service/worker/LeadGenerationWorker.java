package com.dreamstartlabs.integration_service.worker;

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
public class LeadGenerationWorker implements JobHandler {
    private static final Logger log = LoggerFactory.getLogger(LeadGenerationWorker.class);
    private final RestTemplate restTemplate;
    private final String crmBackendUrl;

    public LeadGenerationWorker(RestTemplate restTemplate, @Value("${crm.backend.url}") String crmBackendUrl) {
        this.restTemplate = restTemplate;
        this.crmBackendUrl = crmBackendUrl;
    }

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        Map<String, Object> payload = job.getVariablesAsMap();
        payload.put("process_instance_id", job.getProcessInstanceKey());
        log.info("LeadGenerationWorker payload={}", payload);

        String createLoanRequestUrl = crmBackendUrl + "/api/method/dreamlink.api.loan_request_flow.create_loan_request";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);

        ResponseEntity<String> response = restTemplate.exchange(createLoanRequestUrl, HttpMethod.POST, requestEntity, String.class);
        log.info("LeadGenerationWorker response={}", response);

        client.newCompleteCommand(job.getKey()).variables(payload).send().join();
    }
}
