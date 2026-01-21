package com.dreamstartlabs.integration_service.config;

import io.camunda.client.CamundaClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.Duration;

@Configuration
public class CamundaConfig {
    @Value("${camunda.client.rest-address}")
    private String restAddress;

    @Value("${camunda.client.request-timeout}")
    private Duration requestTimeout;

    @Bean
    public CamundaClient camundaClient() {
        return CamundaClient.newClientBuilder()
                .restAddress(URI.create(restAddress))
                .defaultRequestTimeout(requestTimeout)
                .build();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}