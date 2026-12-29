package com.churn.churn_ai_service;

import ai.onnxruntime.OrtException;
import com.churn.churn_ai_service.genai.RetentionAdvisor;
import com.churn.churn_ai_service.ml.ChurnModel;
import com.churn.churn_ai_service.xai.ExplanationService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChurnController {

    private final CustomerClient customerClient;
    private final ChurnModel model;
    private final ExplanationService explanation;
    private final RetentionAdvisor advisor;

    public ChurnController(CustomerClient customerClient, ChurnModel model,
                           ExplanationService explanation, RetentionAdvisor advisor) {
        this.customerClient = customerClient;
        this.model = model;
        this.explanation = explanation;
        this.advisor = advisor;
    }

    @GetMapping("/api/churn/customers/{id}")
    public Map<String, Object> customer(@PathVariable("id") String id) {
        return customerClient.getCustomer(id);
    }

    @GetMapping("/api/churn/predict/{id}")
    public Map<String, Object> predict(@PathVariable("id") String id) throws OrtException {
        float[] x = model.encode(customerClient.getCustomer(id));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("customerId", id);
        result.put("riskScore", Math.round(model.probability(x) * 1000) / 10.0);
        result.put("facteurs", explanation.explain(x));
        return result;
    }

    @GetMapping("/api/advisor/{id}")
    @SuppressWarnings("unchecked")
    public Map<String, Object> advise(@PathVariable("id") String id) throws OrtException {
        Map<String, Object> result = predict(id);
        result.put("conseil", advisor.advise(
                (Double) result.get("riskScore"),
                (List<ExplanationService.Factor>) result.get("facteurs")));
        return result;
    }
}
