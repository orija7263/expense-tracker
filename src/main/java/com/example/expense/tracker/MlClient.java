package com.example.expense.tracker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

    @Component
    public class MlClient {

        private final RestClient restClient;

        public MlClient(@Value("${ml.service.url:http://localhost:8000}") String baseUrl) {
            this.restClient = RestClient.builder()
                    .baseUrl(baseUrl)
                    .build();
        }

        public PredictResponse predict(String description) {
            return restClient.post()
                    .uri("/predict")
                    .body(new PredictRequest(description))
                    .retrieve()
                    .body(PredictResponse.class);
        }
    }

