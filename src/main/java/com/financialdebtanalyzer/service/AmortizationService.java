package com.financialdebtanalyzer.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import com.financialdebtanalyzer.domain.dto.amortization.AmortizationRequest;
import com.financialdebtanalyzer.domain.dto.amortization.AmortizationResponse;
import com.financialdebtanalyzer.domain.dto.amortization.AmortizationScheduleEntry;

public class AmortizationService {

    public AmortizationResponse calculateAmortization(AmortizationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Amortization request cannot be null.");
        }

        // Validate required inputs before performing calculations.
        if (request.currentPrincipalBalance() == null
                || request.annualInterestRate() == null
                || request.monthlyPayment() == null) {
            throw new IllegalArgumentException(
                    "Principal balance, annual interest rate, and monthly payment are required.");
        }

        // Normalize monetary values to two decimal places.
        BigDecimal monthlyPayment = request.monthlyPayment()
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal additionalPayment = request.additionalMonthlyPayment() != null
                ? request.additionalMonthlyPayment().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);

        BigDecimal remainingBalance = request.currentPrincipalBalance()
                .setScale(2, RoundingMode.HALF_UP);

        // Validate financial values.
        if (remainingBalance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Principal balance must be greater than zero.");
        }

        if (request.annualInterestRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Annual interest rate cannot be negative.");
        }

        if (monthlyPayment.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Monthly payment must be greater than zero.");
        }

        if (additionalPayment.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Additional monthly payment cannot be negative.");
        }

        List<AmortizationScheduleEntry> schedule = new ArrayList<>();

        // Convert annual percentage rate into a monthly decimal rate.
        BigDecimal monthlyInterestRate = request.annualInterestRate()
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);

        int paymentNumber = 0;

        // Calculate first month's interest to validate payment sufficiency.
        BigDecimal firstMonthInterest = remainingBalance
                .multiply(monthlyInterestRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal combinedPayment = monthlyPayment.add(additionalPayment);

        if (combinedPayment.compareTo(firstMonthInterest) <= 0) {
            throw new IllegalArgumentException(
                    "The combined monthly payment must exceed the monthly interest.");
        }

        // Generate the amortization schedule.
        while (remainingBalance.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal interestPaid = remainingBalance
                    .multiply(monthlyInterestRate)
                    .setScale(2, RoundingMode.HALF_UP);

            paymentNumber++;

            BigDecimal totalPayment = monthlyPayment.add(additionalPayment);

            // Never apply more principal than the outstanding balance.
            BigDecimal principalPaid = totalPayment.subtract(interestPaid)
                    .min(remainingBalance)
                    .setScale(2, RoundingMode.HALF_UP);

            // Adjust the final payment to the exact payoff amount.
            BigDecimal actualPayment = interestPaid.add(principalPaid);

            remainingBalance = remainingBalance.subtract(principalPaid);

            AmortizationScheduleEntry entry = new AmortizationScheduleEntry(
                    paymentNumber,
                    actualPayment,
                    interestPaid,
                    principalPaid,
                    remainingBalance);

            schedule.add(entry);
        }

        // Calculate simulation totals.
        BigDecimal totalInterestPaid = schedule.stream()
                .map(AmortizationScheduleEntry::interestPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmountPaid = schedule.stream()
                .map(AmortizationScheduleEntry::totalPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AmortizationResponse(
                schedule,
                totalInterestPaid,
                totalAmountPaid,
                paymentNumber);
    }

}
