package com.legacybank.service;

import com.legacybank.dao.AccountDao;
import com.legacybank.dao.TransferDao;
import com.legacybank.dto.TransferRequest;
import com.legacybank.dto.TransferResponse;
import com.legacybank.exception.AccountNotFoundException;
import com.legacybank.exception.BankException;
import com.legacybank.exception.InsufficientBalanceException;
import com.legacybank.model.Account;
import com.legacybank.model.TransactionHistory;
import com.legacybank.util.ValidationUtil;
import java.math.BigDecimal;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {
    @Autowired
    private AccountDao accountDao;

    @Autowired
    private TransferDao transferDao;

    @Transactional(rollbackFor = Exception.class)
    public TransferResponse transferMoney(TransferRequest request) throws BankException {
        if (request == null) {
            throw new BankException("Transfer request cannot be empty");
        }

        if (ValidationUtil.isBlank(request.getFromAccount())) {
            throw new BankException("From account is required");
        }

        if (ValidationUtil.isBlank(request.getToAccount())) {
            throw new BankException("To account is required");
        }

        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new BankException("From account and to account cannot be same");
        }

        if (!ValidationUtil.isPositiveAmount(request.getAmount())) {
            throw new BankException("Amount must be greater than zero");
        }

        Account fromAccount = accountDao.findAccountByNumber(request.getFromAccount());
        if (fromAccount == null) {
            throw new AccountNotFoundException("Source account not found: " + request.getFromAccount());
        }

        Account toAccount = accountDao.findAccountByNumber(request.getToAccount());
        if (toAccount == null) {
            throw new AccountNotFoundException("Destination account not found: " + request.getToAccount());
        }

        if (!"ACTIVE".equals(fromAccount.getStatus())) {
            throw new BankException("Source account is not active");
        }

        if (!"ACTIVE".equals(toAccount.getStatus())) {
            throw new BankException("Destination account is not active");
        }

        BigDecimal amount = request.getAmount();
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in source account");
        }

        String transactionId = "TXN" + System.currentTimeMillis();

        accountDao.subtractAmount(fromAccount.getAccountNumber(), amount);
        accountDao.addAmount(toAccount.getAccountNumber(), amount);

        TransactionHistory history = new TransactionHistory();
        history.setTransactionId(transactionId);
        history.setFromAccount(fromAccount.getAccountNumber());
        history.setToAccount(toAccount.getAccountNumber());
        history.setAmount(amount);
        history.setCurrency(fromAccount.getCurrency());
        history.setRemarks(request.getRemarks());
        history.setStatus("SUCCESS");
        history.setCreatedDate(new Date());
        transferDao.insertTransaction(history);

        TransferResponse response = new TransferResponse();
        response.setStatus("SUCCESS");
        response.setTransactionId(transactionId);
        response.setMessage("Transfer completed successfully");
        return response;
    }
}
