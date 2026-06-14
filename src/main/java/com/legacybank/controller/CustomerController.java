package com.legacybank.controller;

import com.legacybank.dto.CustomerDetailsResponse;
import com.legacybank.dto.CustomerSearchResponse;
import com.legacybank.exception.CustomerNotFoundException;
import com.legacybank.service.CustomerService;
import com.legacybank.util.ResponseUtil;
import javax.servlet.http.HttpServletRequest;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private static final Logger LOGGER = Logger.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    @ResponseBody
    public Object searchCustomers(HttpServletRequest request) {
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String customerId = request.getParameter("customerId");

        try {
            CustomerSearchResponse response = customerService.searchCustomers(name, phone, customerId);
            return response;
        } catch (Exception ex) {
            LOGGER.error("Error while searching customer", ex);
            return ResponseUtil.error("Unable to search customers");
        }
    }

    @RequestMapping(value = "/{customerId}", method = RequestMethod.GET)
    @ResponseBody
    public Object getCustomerDetails(@PathVariable("customerId") String customerId) {
        try {
            CustomerDetailsResponse response = customerService.getCustomerDetails(customerId);
            return response;
        } catch (CustomerNotFoundException ex) {
            LOGGER.warn("Customer not found: " + customerId);
            return ResponseUtil.error(ex.getMessage());
        } catch (Exception ex) {
            LOGGER.error("Error while loading customer details", ex);
            return ResponseUtil.error("Technical error while loading customer details");
        }
    }
}
