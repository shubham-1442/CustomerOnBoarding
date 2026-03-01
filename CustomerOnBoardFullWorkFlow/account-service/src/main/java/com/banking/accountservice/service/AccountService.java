package com.banking.accountservice.service;
import com.banking.accountservice.model.Account;
import com.banking.accountservice.repository.AccountRepository;

import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class AccountService {
    @Autowired
    private AccountRepository accountRepository;
    public Account createAccount(Account account) {
    	  String generatedAccountNumber = generateNumericAccountNumber();
          account.setAccountNumber(generatedAccountNumber);
          account.setStatus("ACTIVE");
          return accountRepository.save(account);
    }
    private String generateNumericAccountNumber() {
        long number = (long)(Math.random() * 1_000_000_0000L); // 10-digit random number
        return String.format("%010d", number); // ensures leading zeros
    }
	public List<Account> getAccountsByCustomerId(String customerId) {
        return accountRepository.findByCustomerId(customerId);
    }
	public Account updateBalance(Long id, Double newBalance) {
	    Account account = accountRepository.findById(id)
	        .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

	    account.setBalance(newBalance);
	    return accountRepository.save(account);
	}

}