package com.banking.accountservice.controller;

import com.banking.accountservice.model.Account;
import com.banking.accountservice.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/account")
@Tag(name = "Account Controller", description = "Handles account creation and fetching accounts by customer ID")
 // Apply security if using JWT
public class AccountController {
	@Autowired
	private AccountService accountService;

	@Operation(summary = "Create a new bank account", description = "Creates a new bank account for a verified customer")
	@PostMapping("/create")
	public ResponseEntity<Account> createAccount(
			@RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Account object to be created", required = true) Account account) {
		Account created = accountService.createAccount(account);
		return ResponseEntity.ok(created);
	}

	@Operation(summary = "Get accounts by customer ID", description = "Retrieves all accounts associated with a given customer ID")
	@GetMapping("/customer/{customerId}")
	public ResponseEntity<List<Account>> getAccounts(@PathVariable String customerId) {
		return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
	}

	@Operation(summary = "Update account balance", description = "Updates the balance of an account and sends an email notification to the customer")
	@PutMapping("/updateBalance/{id}")
	public ResponseEntity<Account> updateBalance(@PathVariable("id") Long id,
			@RequestParam Double newBalance) {
		Account updatedAccount = accountService.updateBalance(id, newBalance);
		return ResponseEntity.ok(updatedAccount);
	}
}

