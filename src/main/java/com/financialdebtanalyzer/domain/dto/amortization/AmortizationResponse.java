package com.financialdebtanalyzer.domain.dto.amortization;

import java.math.BigDecimal;
import java.util.List;

public record AmortizationResponse(
        List<AmortizationScheduleEntry> schedule,
        BigDecimal totalInterestPaid,
        BigDecimal totalAmountPaid,
        Integer totalPayments
) {
}
