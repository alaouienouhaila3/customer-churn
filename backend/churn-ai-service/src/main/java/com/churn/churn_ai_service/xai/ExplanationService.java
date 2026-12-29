package com.churn.churn_ai_service.xai;

import ai.onnxruntime.OrtException;
import com.churn.churn_ai_service.ml.ChurnModel;
import java.util.*;
import org.springframework.stereotype.Service;

/** Composant XAI : perturbation groupee (chaque facteur est remplace par sa moyenne). */
@Service
public class ExplanationService {

    public record Factor(String facteur, double impact) {
    }

    private final ChurnModel model;

    public ExplanationService(ChurnModel model) {
        this.model = model;
    }

    public List<Factor> explain(float[] x) throws OrtException {
        float score = model.probability(x);
        List<String> names = model.names();

        Map<String, List<Integer>> groups = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            boolean oneHot = name.startsWith("InternetService_")
                    || name.startsWith("Contract_") || name.startsWith("PaymentMethod_");
            String group = oneHot ? name.substring(0, name.indexOf('_')) : name;
            groups.computeIfAbsent(group, k -> new ArrayList<>()).add(i);
        }

        List<Factor> factors = new ArrayList<>();
        for (var group : groups.entrySet()) {
            float[] copy = x.clone();
            String label = group.getKey();
            for (int i : group.getValue()) {
                copy[i] = model.mean(i);
                if (group.getValue().size() == 1 || x[i] == 1f) {
                    label = model.label(i);
                }
            }
            double impact = score - model.probability(copy);
            factors.add(new Factor(label, Math.round(impact * 1000) / 10.0));
        }
        factors.sort(Comparator.comparingDouble((Factor f) -> Math.abs(f.impact())).reversed());
        return factors.subList(0, 5);
    }
}
