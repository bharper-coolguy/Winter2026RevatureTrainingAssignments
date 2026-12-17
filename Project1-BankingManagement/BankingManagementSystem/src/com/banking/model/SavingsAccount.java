package com.banking.model;

import java.time.LocalDateTime;

// This type of account has a minimum balance ($100)
public class SavingsAccount extends Account{
	
	public static final double MINIMUM_BALANCE = 100.0;

	public SavingsAccount(long account_number, int customer_id, double balance, LocalDateTime created_date) {
		super(account_number, customer_id, "Savings", balance, created_date);
	}
	
	public SavingsAccount(int customer_id) {
		super(customer_id, "Savings");
	}
	
	public long getAccountNumber() {
		return super.account_number;
	}

	@Override
	public double getMinimumBalance() {
		return MINIMUM_BALANCE;
	}
	
	@Override
	public String getAccountType() {
		return "Savings";
	}
	
}
