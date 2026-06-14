package com.legacybank.dto;

import com.legacybank.model.Customer;
import java.util.List;

public class CustomerSearchResponse {
    private String status;
    private String message;
    private List<Customer> customers;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
    }
}
