package com.financialdebtanalyzer.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.assertj.core.api.Assertions.assertThat;

import com.financialdebtanalyzer.domain.entity.Loan;
import com.financialdebtanalyzer.domain.entity.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class LoanRepositoryTest {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindLoansByUserId() {
        User user = new User();
        user.setFirstName("Alice");
        user.setLastName("Smith");
        user.setEmail("aliceSmith@gmail.com");
        user.setPasswordHash("hashedpassword");

        userRepository.save(user);

        Loan loan1 = new Loan();
        loan1.setUser(user);
        loan1.setOriginalPrincipal(new BigDecimal("25000.00"));
        loan1.setCurrentPrincipalBalance(new BigDecimal("19450.00"));
        loan1.setAnnualInterestRate(new BigDecimal("5.250"));
        loan1.setMonthlyPayment(new BigDecimal("450.00"));
        loan1.setOriginalTermMonths(60);
        loan1.setLoanStartDate(LocalDate.of(2024, 1, 15));

        Loan loan2 = new Loan();
        loan2.setUser(user);
        loan2.setOriginalPrincipal(new BigDecimal("18000.00"));
        loan2.setCurrentPrincipalBalance(new BigDecimal("12000.00"));
        loan2.setAnnualInterestRate(new BigDecimal("6.500"));
        loan2.setMonthlyPayment(new BigDecimal("350.00"));
        loan2.setOriginalTermMonths(48);
        loan2.setLoanStartDate(LocalDate.of(2025, 1, 15));

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        List<Loan> foundLoans = loanRepository.findByUserId(user.getId());

        assertThat(foundLoans).hasSize(2);
        assertThat(foundLoans).allSatisfy(loan -> assertThat(loan.getUser().getId()).isEqualTo(user.getId()));
    }

    @Test
    void shouldNotReturnLoansBelongingToAnotherUser() {
        
        User user1 = new User();
        user1.setFirstName("Bob");
        user1.setLastName("Johnson");
        user1.setEmail("bobJohnson@gmail.com");
        user1.setPasswordHash("hashedpassword");

        User user2 = new User();
        user2.setFirstName("Charlie");
        user2.setLastName("Brown");
        user2.setEmail("charlieBrown@gmail.com");
        user2.setPasswordHash("hashedpassword");

        userRepository.save(user1);
        userRepository.save(user2);

        Loan loan1 = new Loan();
        loan1.setUser(user1);
        loan1.setOriginalPrincipal(new BigDecimal("25000.00"));
        loan1.setCurrentPrincipalBalance(new BigDecimal("19450.00"));
        loan1.setAnnualInterestRate(new BigDecimal("5.250"));
        loan1.setMonthlyPayment(new BigDecimal("450.00"));
        loan1.setOriginalTermMonths(60);
        loan1.setLoanStartDate(LocalDate.of(2024, 1, 15));

        Loan loan2 = new Loan();
        loan2.setUser(user2);
        loan2.setOriginalPrincipal(new BigDecimal("18000.00"));
        loan2.setCurrentPrincipalBalance(new BigDecimal("12000.00"));
        loan2.setAnnualInterestRate(new BigDecimal("6.500"));
        loan2.setMonthlyPayment(new BigDecimal("350.00"));
        loan2.setOriginalTermMonths(48);
        loan2.setLoanStartDate(LocalDate.of(2025, 1, 15));

        loanRepository.save(loan1);
        loanRepository.save(loan2);

        List<Loan> foundLoans = loanRepository.findByUserId(user1.getId());

        assertThat(foundLoans).hasSize(1);
        assertThat(foundLoans).allSatisfy(loan -> assertThat(loan.getUser().getId()).isEqualTo(user1.getId()));
    }

}