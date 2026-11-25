package com.financialdebtanalyzer.domain.dto.amortization;


import java.math.BigDecimal;

public record AmortizationScheduleEntry(
        Integer paymentNumber,
        BigDecimal totalPayment,
        BigDecimal interestPaid,
        BigDecimal principalPaid,
        BigDecimal remainingBalance
) {
}
