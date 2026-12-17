package com.banking.model;

import java.time.LocalDateTime;

// This type of account doesn't have a minimum balance
public class CurrentAccount extends Account{

	public CurrentAccount(long account_number, int customer_id, double balance, LocalDateTime created_date) {
		super(account_number, customer_id, "Current", balance, created_date);
	}

	public CurrentAccount(int customer_id) {
		super(customer_id, "Current");
	}

	@Override
	public double getMinimumBalance() {
		return 0;
	}
	
	@Override
	public String getAccountType() {
		return "Current";
	}
	
}
