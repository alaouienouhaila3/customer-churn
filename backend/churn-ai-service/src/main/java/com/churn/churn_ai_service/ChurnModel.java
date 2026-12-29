package com.churn.churn_ai_service;

import ai.onnxruntime.*;
import java.io.InputStream;
import java.util.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class ChurnModel {

    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final OrtSession session;
    private final List<String> names = new ArrayList<>();
    private final float[] means;
    private final Map<String, String> labels = new HashMap<>();

    public ChurnModel() throws Exception {
        try (InputStream in = new ClassPathResource("model/churn_model.onnx").getInputStream()) {
            session = env.createSession(in.readAllBytes());
        }
        try (InputStream in = new ClassPathResource("model/feature_metadata.json").getInputStream()) {
            JsonNode meta = new ObjectMapper().readTree(in);
            meta.get("feature_names").forEach(n -> names.add(n.asString()));
            means = new float[names.size()];
            for (int i = 0; i < means.length; i++) {
                means[i] = (float) meta.get("feature_means").get(i).asDouble();
                String name = names.get(i);
                labels.put(name, meta.get("human_labels").get(name).asString());
            }
        }
    }

    public Map<String, Object> predict(Map<String, Object> customer) throws OrtException {
        float[] x = encode(customer);
        float score = probability(x);

        // Perturbation groupee : on remplace un facteur par sa moyenne et on mesure l'effet
        Map<String, List<Integer>> groups = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            int cut = name.indexOf('_');
            boolean oneHot = name.startsWith("InternetService_")
                    || name.startsWith("Contract_") || name.startsWith("PaymentMethod_");
            String group = oneHot ? name.substring(0, cut) : name;
            groups.computeIfAbsent(group, k -> new ArrayList<>()).add(i);
        }

        List<Map<String, Object>> factors = new ArrayList<>();
        for (var group : groups.entrySet()) {
            float[] copy = x.clone();
            String label = group.getKey();
            for (int i : group.getValue()) {
                copy[i] = means[i];
                if (group.getValue().size() == 1 || x[i] == 1f) {
                    label = labels.get(names.get(i));
                }
            }
            double impact = score - probability(copy);
            factors.add(Map.of(
                    "facteur", label,
                    "impact", Math.round(impact * 1000) / 10.0));
        }
        factors.sort(Comparator.comparingDouble(
                (Map<String, Object> f) -> Math.abs((Double) f.get("impact"))).reversed());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("customerId", customer.get("customerId"));
        result.put("riskScore", Math.round(score * 1000) / 10.0);
        result.put("facteurs", factors.subList(0, 5));
        return result;
    }

    private float[] encode(Map<String, Object> c) {
        Map<String, Float> f = new HashMap<>();
        f.put("tenure", number(c.get("tenure")));
        f.put("MonthlyCharges", number(c.get("monthlyCharges")));
        f.put("TotalCharges", number(c.get("totalCharges")));
        f.put("SeniorCitizen", number(c.get("seniorCitizen")));
        f.put("is_male", flag("Male".equals(c.get("gender"))));
        f.put("Partner", yes(c.get("partner")));
        f.put("Dependents", yes(c.get("dependents")));
        f.put("PhoneService", yes(c.get("phoneService")));
        f.put("PaperlessBilling", yes(c.get("paperlessBilling")));
        f.put("MultipleLines", yes(c.get("multipleLines")));
        f.put("OnlineSecurity", yes(c.get("onlineSecurity")));
        f.put("OnlineBackup", yes(c.get("onlineBackup")));
        f.put("DeviceProtection", yes(c.get("deviceProtection")));
        f.put("TechSupport", yes(c.get("techSupport")));
        f.put("StreamingTV", yes(c.get("streamingTv")));
        f.put("StreamingMovies", yes(c.get("streamingMovies")));
        f.put("InternetService_" + c.get("internetService"), 1f);
        f.put("Contract_" + c.get("contract"), 1f);
        f.put("PaymentMethod_" + c.get("paymentMethod"), 1f);

        float[] x = new float[names.size()];
        for (int i = 0; i < x.length; i++) {
            x[i] = f.getOrDefault(names.get(i), 0f);
        }
        return x;
    }

    private float probability(float[] x) throws OrtException {
        String input = session.getInputNames().iterator().next();
        try (OnnxTensor tensor = OnnxTensor.createTensor(env, new float[][] {x});
             OrtSession.Result result = session.run(Map.of(input, tensor))) {
            Object output = result.get(1).getValue();
            if (output instanceof float[][] p) {
                return p[0][1];
            }
            Object first = ((List<?>) output).get(0);
            if (first instanceof OnnxValue value) {
                first = value.getValue();
            }
            for (var e : ((Map<?, ?>) first).entrySet()) {
                if ("1".equals(e.getKey().toString())) {
                    return ((Number) e.getValue()).floatValue();
                }
            }
            throw new IllegalStateException("Probabilite de la classe 1 introuvable");
        }
    }

    private static float number(Object v) {
        return v == null ? 0f : ((Number) v).floatValue();
    }

    private static float yes(Object v) {
        return flag("Yes".equals(v));
    }

    private static float flag(boolean b) {
        return b ? 1f : 0f;
    }
}
