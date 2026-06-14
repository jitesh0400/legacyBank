package com.legacybank.controller;

import com.legacybank.dto.TransferRequest;
import com.legacybank.dto.TransferResponse;
import com.legacybank.exception.BankException;
import com.legacybank.service.TransferService;
import com.legacybank.util.ResponseUtil;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferController {
    private static final Logger LOGGER = Logger.getLogger(TransferController.class);

    @Autowired
    private TransferService transferService;

    @RequestMapping(method = RequestMethod.POST)
    @ResponseBody
    public Object transferMoney(@RequestBody TransferRequest request) {
        try {
            TransferResponse response = transferService.transferMoney(request);
            return response;
        } catch (BankException ex) {
            LOGGER.warn("Transfer failed: " + ex.getMessage());
            return ResponseUtil.error(ex.getMessage());
        } catch (Exception ex) {
            LOGGER.error("Unexpected transfer failure", ex);
            return ResponseUtil.error("Transfer failed due to technical problem");
        }
    }
}
