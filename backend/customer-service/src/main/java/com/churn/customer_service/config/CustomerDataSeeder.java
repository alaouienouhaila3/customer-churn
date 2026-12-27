package com.churn.customer_service.config;

import com.churn.customer_service.model.Customer;
import com.churn.customer_service.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs automatically once at startup.
 * If the PostgreSQL 'customers' table is empty, seeds it with the 50 real
 * unseen test customers exported from 02_DATA_PROCESSING.ipynb.
 */
@Component
public class CustomerDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CustomerDataSeeder.class);
    private final CustomerRepository customerRepository;

    public CustomerDataSeeder(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Avoid duplicating rows on restart
        if (customerRepository.count() > 0) {
            log.info("Database already contains {} customers. Skipping CSV seeding.", customerRepository.count());
            return;
        }

        ClassPathResource resource = new ClassPathResource("sample_customers_raw.csv");
        List<Customer> customers = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            // Skip header row
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] cols = line.split(",");

                Customer c = new Customer();
                c.setCustomerId(cols[0].trim());
                c.setGender(cols[1].trim());
                c.setSeniorCitizen(Integer.parseInt(cols[2].trim()));
                c.setPartner(cols[3].trim());
                c.setDependents(cols[4].trim());
                c.setTenure(Integer.parseInt(cols[5].trim()));
                c.setPhoneService(cols[6].trim());
                c.setMultipleLines(cols[7].trim());
                c.setInternetService(cols[8].trim());
                c.setOnlineSecurity(cols[9].trim());
                c.setOnlineBackup(cols[10].trim());
                c.setDeviceProtection(cols[11].trim());
                c.setTechSupport(cols[12].trim());
                c.setStreamingTv(cols[13].trim());
                c.setStreamingMovies(cols[14].trim());
                c.setContract(cols[15].trim());
                c.setPaperlessBilling(cols[16].trim());
                c.setPaymentMethod(cols[17].trim());
                c.setMonthlyCharges(Double.parseDouble(cols[18].trim()));
                c.setTotalCharges(Double.parseDouble(cols[19].trim()));
                c.setActualChurn(cols[20].trim());

                customers.add(c);
            }
        }

        customerRepository.saveAll(customers);
        log.info("SUCCESS: Seeded {} sample customers into PostgreSQL!", customers.size());
    }
}