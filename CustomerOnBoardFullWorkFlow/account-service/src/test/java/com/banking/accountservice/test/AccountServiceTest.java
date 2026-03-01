package com.banking.accountservice.test;
import com.banking.accountservice.model.Account;
import com.banking.accountservice.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import com.banking.accountservice.service.AccountService;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private AccountService accountService;
    private static final Pattern TEN_DIGITS = Pattern.compile("^\\d{10}$");
    @Test
    void createAccount_generates10DigitNumber_setsActive_andPersists() {
        // Arrange
        Account input = new Account();
        input.setCustomerId("CUST-123");
        // Have the repo return whatever entity it receives (common pattern)
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0, Account.class));
        // Act
        Account saved = accountService.createAccount(input);
        // Assert (returned object)
        assertThat(saved.getStatus()).isEqualTo("ACTIVE");
        assertThat(saved.getAccountNumber())
                .isNotNull()
                .matches(TEN_DIGITS); // ensures 10 numeric chars (leading zeros allowed)
        // Assert (what was sent to repository)
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository, times(1)).save(captor.capture());
        Account toPersist = captor.getValue();
        assertThat(toPersist.getCustomerId()).isEqualTo("CUST-123");
        assertThat(toPersist.getStatus()).isEqualTo("ACTIVE");
        assertThat(toPersist.getAccountNumber()).matches(TEN_DIGITS);
    }
    @Test
    void getAccountsByCustomerId_returnsRepositoryResult() {
        // Arrange
        String customerId = "CUST-999";
        Account a1 = new Account(); a1.setCustomerId(customerId); a1.setAccountNumber("1234567890");
        Account a2 = new Account(); a2.setCustomerId(customerId); a2.setAccountNumber("0987654321");
        List<Account> expected = Arrays.asList(a1, a2);
        when(accountRepository.findByCustomerId(customerId)).thenReturn(expected);
        // Act
        List<Account> result = accountService.getAccountsByCustomerId(customerId);
        // Assert
        assertThat(result).hasSize(2).containsExactlyElementsOf(expected);
        verify(accountRepository, times(1)).findByCustomerId(customerId);
        verifyNoMoreInteractions(accountRepository);
    }
}