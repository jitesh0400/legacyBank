package com.legacybank.util;

import java.math.BigDecimal;

public class ValidationUtil {
    public static boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }

    public static boolean isPositiveAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }
}
