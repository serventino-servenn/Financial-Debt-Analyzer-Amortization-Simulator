package com.financialdebtanalyzer.domain.dto.amortization;

import java.math.BigDecimal;

public record AmortizationRequest(

    BigDecimal currentPrincipalBalance,

    BigDecimal annualInterestRate,

    BigDecimal monthlyPayment,

    BigDecimal additionalMonthlyPayment
){

}