package com.financialdebtanalyzer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.financialdebtanalyzer.domain.dto.amortization.AmortizationRequest;
import com.financialdebtanalyzer.domain.dto.amortization.AmortizationResponse;
import com.financialdebtanalyzer.domain.dto.amortization.AmortizationScheduleEntry;

class AmortizationServiceTest {

    private AmortizationService amortizationService;

    @BeforeEach
    void setUp() {
        amortizationService = new AmortizationService();
    }

    /**
     * Verifies that the amortization engine correctly calculates the first
     * month's interest, principal reduction, and remaining balance for a
     * standard auto loan with no additional monthly payments.
     */
    @Test
    void shouldCalculateNormalAmortizationSchedule() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);

        assertThat(firstPayment.paymentNumber()).isEqualTo(1);
        assertThat(firstPayment.interestPaid())
                .isEqualByComparingTo("120.00");
        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("280.00");
        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("11720.00");

        assertThat(response.totalPayments()).isGreaterThan(0);
        assertThat(response.totalInterestPaid()).isPositive();
        assertThat(response.totalAmountPaid()).isGreaterThan(
                new BigDecimal("12000.00"));
    }

    /**
     * Verifies that a loan with 0% APR generates a valid amortization
     * schedule without charging interest.
     */
    @Test
    void shouldCalculateAmortizationForZeroPercentApr() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                BigDecimal.ZERO,
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);

        assertThat(firstPayment.interestPaid())
                .isEqualByComparingTo("0.00");
        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("400.00");
        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("11600.00");

        assertThat(response.totalPayments()).isEqualTo(30);
        assertThat(response.totalInterestPaid())
                .isEqualByComparingTo("0.00");
        assertThat(response.totalAmountPaid())
                .isEqualByComparingTo("12000.00");
    }

    /**
     * Verifies that additional monthly principal payments reduce the
     * outstanding balance faster and decrease the total repayment period
     * and interest paid.
     */
    @Test
    void shouldApplyAdditionalMonthlyPayments() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                new BigDecimal("100.00"));

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);

        assertThat(firstPayment.interestPaid())
                .isEqualByComparingTo("120.00");
        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("380.00");
        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("11620.00");

        // Extra payments should reduce repayment time and total interest.
        assertThat(response.totalPayments()).isLessThan(30);
        assertThat(response.totalInterestPaid())
                .isLessThan(new BigDecimal("2010.00"));
    }

    /**
     * Verifies that the final payment is adjusted to cover only the
     * remaining principal and accrued interest instead of charging
     * the full contractual monthly payment.
     */
    @Test
    void shouldAdjustFinalPaymentToRemainingBalance() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("1000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry finalPayment = response.schedule().get(response.schedule().size() - 1);

        assertThat(response.totalPayments()).isEqualTo(3);

        assertThat(finalPayment.interestPaid())
                .isEqualByComparingTo("2.16");

        assertThat(finalPayment.principalPaid())
                .isEqualByComparingTo("216.10");

        assertThat(finalPayment.totalPayment())
                .isEqualByComparingTo("218.26");

        assertThat(finalPayment.remainingBalance())
                .isEqualByComparingTo("0.00");
    }

    /**
     * Verifies that the amortization engine rejects a monthly payment
     * that is insufficient to cover the first month's interest.
     */
    @Test
    void shouldRejectPaymentThatDoesNotCoverMonthlyInterest() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("100.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The combined monthly payment must exceed the monthly interest.");
    }

    /**
     * Verifies that the amortization engine rejects a negative annual
     * interest rate.
     */
    @Test
    void shouldRejectNegativeAnnualInterestRate() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("-2.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Annual interest rate cannot be negative.");
    }

    /**
     * Verifies that the amortization engine rejects a zero principal
     * balance because there is no outstanding debt to amortize.
     */
    @Test
    void shouldRejectZeroPrincipalBalance() {

        AmortizationRequest request = new AmortizationRequest(
                BigDecimal.ZERO,
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Principal balance must be greater than zero.");
    }

    /**
     * Verifies that the amortization engine rejects a negative
     * additional monthly payment.
     */
    @Test
    void shouldRejectNegativeAdditionalMonthlyPayment() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                new BigDecimal("-100.00"));

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Additional monthly payment cannot be negative.");
    }

    /**
     * Verifies that a null additional monthly payment is treated as
     * zero, allowing the amortization calculation to proceed normally.
     */
    @Test
    void shouldTreatNullAdditionalPaymentAsZero() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                null);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);

        assertThat(firstPayment.interestPaid())
                .isEqualByComparingTo("120.00");

        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("280.00");

        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("11720.00");

        assertThat(response.totalPayments()).isEqualTo(36);
    }

    /**
     * Verifies that the amortization engine rejects a null request
     * instead of attempting to process missing input.
     */
    @Test
    void shouldRejectNullRequest() {

        assertThatThrownBy(() -> amortizationService.calculateAmortization(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amortization request cannot be null.");
    }

    /**
     * Verifies that the amortization engine rejects a request with
     * a missing contractual monthly payment.
     */
    @Test
    void shouldRejectMissingMonthlyPayment() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                null,
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Principal balance, annual interest rate, and monthly payment are required.");
    }

    /**
     * Verifies that the amortization engine rejects a zero contractual
     * monthly payment.
     */
    @Test
    void shouldRejectZeroMonthlyPayment() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                BigDecimal.ZERO,
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Monthly payment must be greater than zero.");
    }

    /**
     * Verifies that the initial principal balance is rounded to two
     * decimal places before the amortization calculation begins.
     */
    @Test
    void shouldRoundInitialPrincipalBalanceToTwoDecimalPlaces() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("1000.567"),
                BigDecimal.ZERO,
                new BigDecimal("500.00"),
                BigDecimal.ZERO);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);
        AmortizationScheduleEntry finalPayment = response.schedule().get(response.schedule().size() - 1);

        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("500.00");

        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("500.57");

        assertThat(finalPayment.totalPayment())
                .isEqualByComparingTo("0.57");

        assertThat(response.totalPayments()).isEqualTo(3);

        assertThat(finalPayment.remainingBalance())
                .isEqualByComparingTo("0.00");
    }

    @Test
    void shouldRejectNegativePrincipalBalance() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("-1000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Principal balance must be greater than zero.");
    }

    /**
     * Verifies that the amortization engine rejects a negative monthly payment.
     */
    @Test
    void shouldRejectNegativeMonthlyPayment() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("-400.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Monthly payment must be greater than zero.");
    }

    /**
     * Verifies that the amortization engine rejects a missing principal balance.
     */
    @Test
    void shouldRejectMissingPrincipalBalance() {

        AmortizationRequest request = new AmortizationRequest(
                null,
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Principal balance, annual interest rate, and monthly payment are required.");
    }

    /**
     * Verifies that the amortization engine rejects a missing annual interest rate.
     */
    @Test
    void shouldRejectMissingAnnualInterestRate() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                null,
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        assertThatThrownBy(() -> amortizationService.calculateAmortization(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Principal balance, annual interest rate, and monthly payment are required.");
    }

    /**
     * Verifies that the amortization engine rounds the monthly payment
     * to two decimal places before performing calculations.
     */
    @Test
    void shouldRoundMonthlyPaymentToTwoDecimalPlaces() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("1000.00"),
                BigDecimal.ZERO,
                new BigDecimal("500.567"),
                BigDecimal.ZERO);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);

        assertThat(firstPayment.totalPayment())
                .isEqualByComparingTo("500.57");

        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("500.57");

        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("499.43");
    }

    /**
     * Verifies that the amortization engine rounds the additional monthly
     * payment to two decimal places before applying it to principal.
     */
    @Test
    void shouldRoundAdditionalMonthlyPaymentToTwoDecimalPlaces() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("1000.00"),
                BigDecimal.ZERO,
                new BigDecimal("400.00"),
                new BigDecimal("100.567"));

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        AmortizationScheduleEntry firstPayment = response.schedule().get(0);

        assertThat(firstPayment.totalPayment())
                .isEqualByComparingTo("500.57");

        assertThat(firstPayment.principalPaid())
                .isEqualByComparingTo("500.57");

        assertThat(firstPayment.remainingBalance())
                .isEqualByComparingTo("499.43");
    }

    /**
     * Verifies that total interest paid equals the sum of interest
     * calculated across all monthly schedule entries.
     */
    @Test
    void shouldCalculateTotalInterestAsSumOfScheduleInterest() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                BigDecimal.ZERO);

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        BigDecimal expectedTotalInterest = response.schedule().stream()
                .map(AmortizationScheduleEntry::interestPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(response.totalInterestPaid())
                .isEqualByComparingTo(expectedTotalInterest);
    }

    /**
     * Verifies that total amount paid equals the sum of all monthly payments
     * in the amortization schedule.
     */
    @Test
    void shouldCalculateTotalAmountPaidAsSumOfSchedulePayments() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                new BigDecimal("100.00"));

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        BigDecimal expectedTotalAmountPaid = response.schedule().stream()
                .map(AmortizationScheduleEntry::totalPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(response.totalAmountPaid())
                .isEqualByComparingTo(expectedTotalAmountPaid);
    }

    /**
     * Verifies that no monthly payment causes the remaining principal
     * balance to become negative.
     */
    @Test
    void shouldNeverProduceNegativeRemainingBalance() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("1000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                new BigDecimal("500.00"));

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        assertThat(response.schedule())
                .allSatisfy(entry -> assertThat(entry.remainingBalance())
                        .isGreaterThanOrEqualTo(BigDecimal.ZERO));
    }

    /**
     * Verifies that the sum of all principal payments equals the
     * initial outstanding principal balance.
     */
    @Test
    void shouldPayOffEntireInitialPrincipalBalance() {

        AmortizationRequest request = new AmortizationRequest(
                new BigDecimal("12000.00"),
                new BigDecimal("12.0"),
                new BigDecimal("400.00"),
                new BigDecimal("100.00"));

        AmortizationResponse response = amortizationService.calculateAmortization(request);

        BigDecimal totalPrincipalPaid = response.schedule().stream()
                .map(AmortizationScheduleEntry::principalPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(totalPrincipalPaid)
                .isEqualByComparingTo("12000.00");
    }




}
