package com.churn.customer_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA Entity representing a Telecom Customer in PostgreSQL.
 * Maps directly to the 21 attributes from the Telco Customer Churn dataset.
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @Column(name = "customer_id", length = 32)
    private String customerId;

    private String gender;
    private Integer seniorCitizen;   // 0 = No, 1 = Yes
    private String partner;          // Yes / No
    private String dependents;       // Yes / No
    private Integer tenure;          // Months with the company

    private String phoneService;     // Yes / No
    private String multipleLines;    // Yes / No / No phone service
    private String internetService;  // DSL / Fiber optic / No

    private String onlineSecurity;   // Yes / No / No internet service
    private String onlineBackup;     // Yes / No / No internet service
    private String deviceProtection; // Yes / No / No internet service
    private String techSupport;      // Yes / No / No internet service
    private String streamingTv;      // Yes / No / No internet service
    private String streamingMovies;  // Yes / No / No internet service

    private String contract;         // Month-to-month / One year / Two year
    private String paperlessBilling; // Yes / No
    private String paymentMethod;    // Electronic check / Mailed check / Bank transfer / Credit card

    private Double monthlyCharges;
    private Double totalCharges;

    // Historical ground-truth label from CSV ("Yes" / "No"), optional for new customers
    private String actualChurn;

    // Default constructor required by JPA
    public Customer() {
    }

    // --- Standard Getters and Setters ---

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Integer getSeniorCitizen() { return seniorCitizen; }
    public void setSeniorCitizen(Integer seniorCitizen) { this.seniorCitizen = seniorCitizen; }

    public String getPartner() { return partner; }
    public void setPartner(String partner) { this.partner = partner; }

    public String getDependents() { return dependents; }
    public void setDependents(String dependents) { this.dependents = dependents; }

    public Integer getTenure() { return tenure; }
    public void setTenure(Integer tenure) { this.tenure = tenure; }

    public String getPhoneService() { return phoneService; }
    public void setPhoneService(String phoneService) { this.phoneService = phoneService; }

    public String getMultipleLines() { return multipleLines; }
    public void setMultipleLines(String multipleLines) { this.multipleLines = multipleLines; }

    public String getInternetService() { return internetService; }
    public void setInternetService(String internetService) { this.internetService = internetService; }

    public String getOnlineSecurity() { return onlineSecurity; }
    public void setOnlineSecurity(String onlineSecurity) { this.onlineSecurity = onlineSecurity; }

    public String getOnlineBackup() { return onlineBackup; }
    public void setOnlineBackup(String onlineBackup) { this.onlineBackup = onlineBackup; }

    public String getDeviceProtection() { return deviceProtection; }
    public void setDeviceProtection(String deviceProtection) { this.deviceProtection = deviceProtection; }

    public String getTechSupport() { return techSupport; }
    public void setTechSupport(String techSupport) { this.techSupport = techSupport; }

    public String getStreamingTv() { return streamingTv; }
    public void setStreamingTv(String streamingTv) { this.streamingTv = streamingTv; }

    public String getStreamingMovies() { return streamingMovies; }
    public void setStreamingMovies(String streamingMovies) { this.streamingMovies = streamingMovies; }

    public String getContract() { return contract; }
    public void setContract(String contract) { this.contract = contract; }

    public String getPaperlessBilling() { return paperlessBilling; }
    public void setPaperlessBilling(String paperlessBilling) { this.paperlessBilling = paperlessBilling; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Double getMonthlyCharges() { return monthlyCharges; }
    public void setMonthlyCharges(Double monthlyCharges) { this.monthlyCharges = monthlyCharges; }

    public Double getTotalCharges() { return totalCharges; }
    public void setTotalCharges(Double totalCharges) { this.totalCharges = totalCharges; }

    public String getActualChurn() { return actualChurn; }
    public void setActualChurn(String actualChurn) { this.actualChurn = actualChurn; }
}