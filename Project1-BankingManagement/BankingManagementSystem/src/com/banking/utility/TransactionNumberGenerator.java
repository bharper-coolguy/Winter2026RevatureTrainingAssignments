package com.banking.utility;

import java.sql.SQLException;

import com.banking.database.DBConnection;

// Use this to generate a unique identifier for transfers somehow?
// Maybe still increment, just get the biggest number from db?
public class TransactionNumberGenerator {
	private static long next_transaction = 0;
	
	public static void initializeTransferReference(DBConnection dbc) throws SQLException {
		next_transaction = dbc.getHighestTransactionNum();
		//System.out.println("The current highest transaction number is:" + next_transaction);
	}
	
	public static long getNextTransaction() {
		// Incrementing is probably not secure in an actual banking scenario, but it will
		// suffice for this project.
		// Also, I would need a different implementation if I expected to have
		// multiple clients.
		return ++next_transaction;
	}
}
