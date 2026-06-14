package com.legacybank.service;

import com.legacybank.util.ValidationUtil;
import java.math.BigDecimal;
import org.junit.Assert;
import org.junit.Test;

public class ValidationUtilTest {
    @Test
    public void shouldTreatBlankStringAsBlank() {
        Assert.assertTrue(ValidationUtil.isBlank("  "));
    }

    @Test
    public void shouldRejectZeroAmount() {
        Assert.assertFalse(ValidationUtil.isPositiveAmount(BigDecimal.ZERO));
    }

    @Test
    public void shouldAcceptPositiveAmount() {
        Assert.assertTrue(ValidationUtil.isPositiveAmount(new BigDecimal("10.00")));
    }
}
