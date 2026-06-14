package com.legacybank.service;

import com.legacybank.dao.AccountDao;
import com.legacybank.dao.CustomerDao;
import com.legacybank.dto.CustomerDetailsResponse;
import com.legacybank.dto.CustomerSearchResponse;
import com.legacybank.exception.CustomerNotFoundException;
import com.legacybank.model.Account;
import com.legacybank.model.Customer;
import com.legacybank.util.ValidationUtil;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    @Autowired
    private CustomerDao customerDao;

    @Autowired
    private AccountDao accountDao;

    public CustomerSearchResponse searchCustomers(String name, String phone, String customerId) {
        CustomerSearchResponse response = new CustomerSearchResponse();

        if (ValidationUtil.isBlank(name) && ValidationUtil.isBlank(phone) && ValidationUtil.isBlank(customerId)) {
            response.setStatus("ERROR");
            response.setMessage("At least one search parameter is required");
            return response;
        }

        List<Customer> customers = customerDao.searchCustomers(name, phone, customerId);
        response.setStatus("SUCCESS");
        response.setMessage("Customers fetched successfully");
        response.setCustomers(customers);
        return response;
    }

    public CustomerDetailsResponse getCustomerDetails(String customerId) throws CustomerNotFoundException {
        CustomerDetailsResponse response = new CustomerDetailsResponse();

        if (ValidationUtil.isBlank(customerId)) {
            throw new CustomerNotFoundException("Customer id is required");
        }

        Customer customer = customerDao.findCustomerById(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer not found for id: " + customerId);
        }

        List<Account> accounts = accountDao.findAccountsForCustomer(customerId);
        customer.setAccounts(accounts);

        response.setStatus("SUCCESS");
        response.setMessage("Customer details fetched successfully");
        response.setCustomer(customer);
        return response;
    }
}
