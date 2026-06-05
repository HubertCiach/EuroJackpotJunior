package org.example.http.numberGenerator;

import org.example.domain.numbergenerator.RandomNumberGenerable;
import org.example.infrastructure.numbergenerator.http.RandomGeneratorClientConfig;
import org.springframework.web.client.RestTemplate;

public class RandomNumberGeneratorRestTemplateIntegrationTestConfig extends RandomGeneratorClientConfig {

    public RandomNumberGenerable remoteNumberGeneratorClient(int port, int connectionTimeout, int readTimeout) {
        RestTemplate restTemplate = restTemplate(connectionTimeout, readTimeout, restTemplateResponseErrorHandler());
        return remoteNumberGeneratorClient(restTemplate, "http://localhost", port);
    }
}
