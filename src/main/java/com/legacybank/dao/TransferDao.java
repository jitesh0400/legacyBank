package com.legacybank.dao;

import com.legacybank.model.TransactionHistory;
import java.sql.Timestamp;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TransferDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void insertTransaction(TransactionHistory history) {
        String sql = "INSERT INTO TRANSACTION_HISTORY "
                + "(TRANSACTION_ID, FROM_ACCOUNT, TO_ACCOUNT, AMOUNT, CURRENCY, REMARKS, STATUS, CREATED_DATE) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Date date = history.getCreatedDate();
        if (date == null) {
            date = new Date();
        }

        jdbcTemplate.update(sql, new Object[] {
                history.getTransactionId(),
                history.getFromAccount(),
                history.getToAccount(),
                history.getAmount(),
                history.getCurrency(),
                history.getRemarks(),
                history.getStatus(),
                new Timestamp(date.getTime())
        });
    }
}
