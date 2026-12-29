package com.churn.churn_ai_service;

import ai.onnxruntime.OrtException;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChurnController {

    private final CustomerClient customerClient;
    private final ChurnModel model;

    public ChurnController(CustomerClient customerClient, ChurnModel model) {
        this.customerClient = customerClient;
        this.model = model;
    }

    @GetMapping("/api/churn/customers/{id}")
    public Map<String, Object> customer(@PathVariable("id") String id) {
        return customerClient.getCustomer(id);
    }

    @GetMapping("/api/churn/predict/{id}")
    public Map<String, Object> predict(@PathVariable("id") String id) throws OrtException {
        return model.predict(customerClient.getCustomer(id));
    }
}
