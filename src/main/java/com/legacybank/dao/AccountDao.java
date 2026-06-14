package com.legacybank.dao;

import com.legacybank.model.Account;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AccountDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Account findAccountByNumber(String accountNumber) {
        String sql = "SELECT ACCOUNT_NUMBER, CUSTOMER_ID, ACCOUNT_TYPE, BALANCE, CURRENCY, STATUS, LAST_UPDATED "
                + "FROM ACCOUNT WHERE ACCOUNT_NUMBER = ?";
        List<Account> accounts = jdbcTemplate.query(sql, new Object[] {accountNumber}, new AccountRowMapper());
        if (accounts == null || accounts.size() == 0) {
            return null;
        }
        return accounts.get(0);
    }

    public List<Account> findAccountsForCustomer(String customerId) {
        String sql = "SELECT ACCOUNT_NUMBER, CUSTOMER_ID, ACCOUNT_TYPE, BALANCE, CURRENCY, STATUS, LAST_UPDATED "
                + "FROM ACCOUNT WHERE CUSTOMER_ID = ? ORDER BY ACCOUNT_NUMBER";
        return jdbcTemplate.query(sql, new Object[] {customerId}, new AccountRowMapper());
    }

    public int updateBalance(String accountNumber, BigDecimal newBalance) {
        String sql = "UPDATE ACCOUNT SET BALANCE = ?, LAST_UPDATED = CURRENT_TIMESTAMP WHERE ACCOUNT_NUMBER = ?";
        return jdbcTemplate.update(sql, new Object[] {newBalance, accountNumber});
    }

    public int addAmount(String accountNumber, BigDecimal amount) {
        String sql = "UPDATE ACCOUNT SET BALANCE = BALANCE + ?, LAST_UPDATED = CURRENT_TIMESTAMP WHERE ACCOUNT_NUMBER = ?";
        return jdbcTemplate.update(sql, new Object[] {amount, accountNumber});
    }

    public int subtractAmount(String accountNumber, BigDecimal amount) {
        String sql = "UPDATE ACCOUNT SET BALANCE = BALANCE - ?, LAST_UPDATED = CURRENT_TIMESTAMP WHERE ACCOUNT_NUMBER = ?";
        return jdbcTemplate.update(sql, new Object[] {amount, accountNumber});
    }

    private static class AccountRowMapper implements RowMapper<Account> {
        public Account mapRow(ResultSet rs, int rowNum) throws SQLException {
            Account account = new Account();
            account.setAccountNumber(rs.getString("ACCOUNT_NUMBER"));
            account.setCustomerId(rs.getString("CUSTOMER_ID"));
            account.setAccountType(rs.getString("ACCOUNT_TYPE"));
            account.setBalance(rs.getBigDecimal("BALANCE"));
            account.setCurrency(rs.getString("CURRENCY"));
            account.setStatus(rs.getString("STATUS"));
            account.setLastUpdated(rs.getTimestamp("LAST_UPDATED"));
            return account;
        }
    }
}
