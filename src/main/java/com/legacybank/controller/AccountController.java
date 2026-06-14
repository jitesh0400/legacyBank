package com.legacybank.controller;

import com.legacybank.dto.BalanceResponse;
import com.legacybank.exception.BankException;
import com.legacybank.service.AccountService;
import com.legacybank.util.ResponseUtil;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    private static final Logger LOGGER = Logger.getLogger(AccountController.class);

    @Autowired
    private AccountService accountService;

    @RequestMapping(value = "/{accountNumber}/balance", method = RequestMethod.GET)
    @ResponseBody
    public Object getBalance(@PathVariable("accountNumber") String accountNumber) {
        try {
            BalanceResponse response = accountService.getBalance(accountNumber);
            return response;
        } catch (BankException ex) {
            LOGGER.warn("Balance check failed: " + ex.getMessage());
            return ResponseUtil.error(ex.getMessage());
        } catch (Exception ex) {
            LOGGER.error("Unknown error in balance check", ex);
            return ResponseUtil.error("Unable to fetch balance");
        }
    }
}
