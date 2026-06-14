package com.legacybank.dao;

import com.legacybank.model.Customer;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Customer> searchCustomers(String name, String phone, String customerId) {
        String sql = "SELECT CUSTOMER_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE, ADDRESS, STATUS, CREATED_DATE FROM CUSTOMER WHERE 1=1";

        if (name != null && name.trim().length() > 0) {
            sql = sql + " AND (UPPER(FIRST_NAME) LIKE '%" + name.trim().toUpperCase()
                    + "%' OR UPPER(LAST_NAME) LIKE '%" + name.trim().toUpperCase() + "%')";
        }

        if (phone != null && phone.trim().length() > 0) {
            sql = sql + " AND PHONE = '" + phone.trim() + "'";
        }

        if (customerId != null && customerId.trim().length() > 0) {
            sql = sql + " AND CUSTOMER_ID = '" + customerId.trim() + "'";
        }

        sql = sql + " ORDER BY CREATED_DATE DESC";
        System.out.println("Customer search SQL: " + sql);
        return jdbcTemplate.query(sql, new CustomerRowMapper());
    }

    public Customer findCustomerById(String customerId) {
        String sql = "SELECT CUSTOMER_ID, FIRST_NAME, LAST_NAME, EMAIL, PHONE, ADDRESS, STATUS, CREATED_DATE "
                + "FROM CUSTOMER WHERE CUSTOMER_ID = ?";
        List<Customer> customers = jdbcTemplate.query(sql, new Object[] {customerId}, new CustomerRowMapper());
        if (customers == null || customers.size() == 0) {
            return null;
        }
        return customers.get(0);
    }

    private static class CustomerRowMapper implements RowMapper<Customer> {
        public Customer mapRow(ResultSet rs, int rowNum) throws SQLException {
            Customer customer = new Customer();
            customer.setCustomerId(rs.getString("CUSTOMER_ID"));
            customer.setFirstName(rs.getString("FIRST_NAME"));
            customer.setLastName(rs.getString("LAST_NAME"));
            customer.setEmail(rs.getString("EMAIL"));
            customer.setPhone(rs.getString("PHONE"));
            customer.setAddress(rs.getString("ADDRESS"));
            customer.setStatus(rs.getString("STATUS"));
            customer.setCreatedDate(rs.getTimestamp("CREATED_DATE"));
            customer.setAccounts(new ArrayList());
            return customer;
        }
    }
}
