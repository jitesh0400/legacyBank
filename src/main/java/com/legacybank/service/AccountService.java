package com.legacybank.service;

import com.legacybank.dao.AccountDao;
import com.legacybank.dto.BalanceResponse;
import com.legacybank.exception.AccountNotFoundException;
import com.legacybank.exception.BankException;
import com.legacybank.model.Account;
import com.legacybank.util.DateUtil;
import com.legacybank.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountService {
    @Autowired
    private AccountDao accountDao;

    public BalanceResponse getBalance(String accountNumber) throws BankException {
        if (ValidationUtil.isBlank(accountNumber)) {
            throw new AccountNotFoundException("Account number is required");
        }

        Account account = accountDao.findAccountByNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new BankException("Account is not active");
        }

        BalanceResponse response = new BalanceResponse();
        response.setStatus("SUCCESS");
        response.setMessage("Balance fetched successfully");
        response.setAccountNumber(account.getAccountNumber());
        response.setAvailableBalance(account.getBalance());
        response.setCurrency(account.getCurrency());
        response.setLastUpdated(DateUtil.formatDate(account.getLastUpdated()));
        return response;
    }
}
