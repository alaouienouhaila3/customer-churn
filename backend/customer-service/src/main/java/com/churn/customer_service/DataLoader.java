package com.churn.customer_service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository repository;

    public DataLoader(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            return; // data deja chargee
        }
        List<Customer> customers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("sample_customers_raw.csv").getInputStream(),
                StandardCharsets.UTF_8))) {

            String[] header = reader.readLine().replace("\uFEFF", "").split(",");
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",", -1);
                Map<String, String> row = new HashMap<>();
                for (int i = 0; i < header.length; i++) {
                    row.put(header[i].trim(), values[i].trim());
                }
                customers.add(toCustomer(row, customers.size() + 1));
            }
        }
        repository.saveAll(customers);
        System.out.println(customers.size() + " clients charges");
    }

    private Customer toCustomer(Map<String, String> r, int index) {
        Customer c = new Customer();
        c.setCustomerID(r.getOrDefault("customerID", "TEST-" + index));
        c.setGender(r.get("gender"));
        c.setSeniorCitizen(toInt(r.get("SeniorCitizen")));
        c.setPartner(r.get("Partner"));
        c.setDependents(r.get("Dependents"));
        c.setTenure(toInt(r.get("tenure")));
        c.setPhoneService(r.get("PhoneService"));
        c.setMultipleLines(r.get("MultipleLines"));
        c.setInternetService(r.get("InternetService"));
        c.setOnlineSecurity(r.get("OnlineSecurity"));
        c.setOnlineBackup(r.get("OnlineBackup"));
        c.setDeviceProtection(r.get("DeviceProtection"));
        c.setTechSupport(r.get("TechSupport"));
        c.setStreamingTV(r.get("StreamingTV"));
        c.setStreamingMovies(r.get("StreamingMovies"));
        c.setContract(r.get("Contract"));
        c.setPaperlessBilling(r.get("PaperlessBilling"));
        c.setPaymentMethod(r.get("PaymentMethod"));
        c.setMonthlyCharges(toDouble(r.get("MonthlyCharges")));
        c.setTotalCharges(toDouble(r.get("TotalCharges")));
        c.setChurn(r.get("Churn"));
        return c;
    }

    private Integer toInt(String v) {
        return v == null || v.isBlank() ? null : (int) Double.parseDouble(v);
    }

    private Double toDouble(String v) {
        return v == null || v.isBlank() ? null : Double.valueOf(v);
    }
}
