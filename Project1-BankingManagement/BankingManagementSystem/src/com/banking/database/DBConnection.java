package com.banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.TransactionNumberGenerator;

public class DBConnection {
	public Connection getConnection() {
		String dbURL = "jdbc:mysql://localhost:3306/banking?useSSL=false&allowPublicKeyRetrieval=true";
		String dbUser = "banker";
		String dbPass = "strong_password";
		
		try {
			Connection conn = DriverManager.getConnection(dbURL,dbUser,dbPass);
			if (conn != null) {
				return conn;
			} else {
				System.out.println("Incorrect Credentials for database");
			}
		} catch (SQLException e) {
			System.out.println(e);
		}
		return null;
	}
	
	// Note that all db methods throw SQLException so that errors are
	// are propagated back to the main customer interface loop.
	
	// Return the customer's id, or -1 if something went wrong
	public int createCustomer(Customer c) throws SQLException {
		//insert a new customer into the db
		String insertSql = "INSERT INTO Customers "
				+ "(CustomerName, Email, Phone) "
				+ "VALUES (?, ?, ?);";
		String retrieveSql = "SELECT * FROM Customers WHERE Email = ?";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(insertSql);
				PreparedStatement ps2 = conn.prepareStatement(retrieveSql);
		) {
			ps.setString(1, c.getCustomer_name());
			ps.setString(2, c.getEmail());
			ps.setString(3, c.getPhone());
			ps2.setString(1, c.getEmail());
			int rowsUpd = ps.executeUpdate();
			
			// If a row was added, retrieve it to get the id
			if (rowsUpd == 1) {
				try (ResultSet rs = ps2.executeQuery();){
					if (rs.next()) {
						Customer returnC = mapCustomer(rs);
						return returnC.getCustomer_id();
					}
				}
			}
		}
		return -1;
	}
	
	// Method to execute an entire transfer inside a transaction for atomicity
	// Should return the transaction from the sender's point of view so that we can print it
	public Transaction executeTransfer(long sendNum, long receiveNum, double amount) throws SQLException{
		// Already verified that the sending account has a sufficient balance
		// Figure out what the starting balances are for sender and receiver
		double senderBalance = checkBalanceByAccNum(sendNum);
		double receiverBalance = checkBalanceByAccNum(receiveNum);
		
		double newSenderBalance = senderBalance - amount;
		double newReceiverBalance = receiverBalance + amount;
		
		String getFinishedTransaction = "SELECT * FROM Transactions WHERE AccountNumber=? AND TransactionReference=?;";
		// Begin the transaction
		try(Connection conn = getConnection()){
			conn.setAutoCommit(false);
			Savepoint transferStart = conn.setSavepoint();
			try (PreparedStatement ps = conn.prepareStatement(getFinishedTransaction);) {
				// Set up a savepoint here to roll back to if db isn't
				// correct at the end

				// Deduct the amount from the sender
				updateAccountBalanceByAccNum(newSenderBalance, sendNum, conn);

				// Add the amount to the receiver
				updateAccountBalanceByAccNum(newReceiverBalance, receiveNum, conn);

				// Make the transactions
				long trRefNum = TransactionNumberGenerator.getNextTransaction();
				String trRef = tRefBuilder(trRefNum, sendNum, receiveNum);
				Transaction sender = new Transaction(sendNum, "TRANSFER", amount, trRef);
				Transaction receiver = new Transaction(receiveNum, "TRANSFER", amount, trRef);

				// Send the transactions to the database
				createTransaction(sender, conn);
				createTransaction(receiver, conn);
				// Commit changes, if there are any.
				conn.commit();
				// For convenience, turn auto commit back on for getting
				// the transaction
				conn.setAutoCommit(true);
				ps.setLong(1, sendNum);
				ps.setString(2, trRef);
				ResultSet rs = ps.executeQuery();
				rs.next();
				return mapTransaction(rs);
			} catch (SQLException e) {
				// If an SQLException occurs, attempt to rollback
				if (conn != null) {
					try {
						System.out.println("Rolling back the transfer!");
						conn.rollback(transferStart);
					} catch (SQLException ex) {
						//If another error happens when trying to roll back
						// alert the user that rollback failed
						// Could also be the case that retrieving the transaction failed...
						System.out.println("Failed to roll back!");
					}
				}
			}
			return null;
		}
	}
	
	// Update the account to contain the new balance
	// Note that math to calculate the new balance is done in executeTransfer
	// This is a helper method for withdrawals, deposits, and transfers
	// Passing in the connection as a parameter should mean that it can
	// be considered as part of a greater transaction
	private int updateAccountBalanceByAccNum(double newBalance, long accNum, Connection conn) throws SQLException {
		String sql = "UPDATE Accounts SET Balance=? WHERE AccountNumber=?";
		try (PreparedStatement ps = conn.prepareStatement(sql);) {
			ps.setDouble(1, newBalance);
			ps.setLong(2, accNum);
			int rowsUpd = ps.executeUpdate();
			if (rowsUpd == 1) {
				System.out.println("Sucessfully updated account balance!");
				return 1;
			}
		}
		return -1;
	}
	
	// Insert a new transaction into the db
	// Helper method version for sql transactions
	private int createTransaction(Transaction t, Connection conn) throws SQLException {
		String sql = "INSERT INTO Transactions(AccountNumber, TransactionType, Amount, TransactionReference) "
				+ "VALUES (?, ?, ?, ?);";
		try (PreparedStatement ps = conn.prepareStatement(sql);) {
			ps.setLong(1, t.getAccount_number());
			ps.setString(2, t.getTransaction_type());
			ps.setDouble(3, t.getAmount());
			ps.setString(4, t.getTransaction_reference());
			int rowsUpd = ps.executeUpdate();
			if (rowsUpd == 1) {
				System.out.println("Successfully created a transaction!");
				return rowsUpd;
			}
		}
		return -1;
	}
	
	// Get a customer by their given id, or return null if they don't exist
	public Customer getCustomerById(int id) throws SQLException{
		String sql = "SELECT * FROM Customers WHERE CustomerId = ?";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		){
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapCustomer(rs);
				}
			}
		}
		return null;
	}
	
	// Insert a new Account into the db, or -1 if it failed in a weird way that didn't
	// throw an SQLException
	// Returns the accountNum
	public long createAccount(Account a) throws SQLException {
		String insertSql = "INSERT INTO Accounts(CustomerId, AccountType)"
				+ "VALUES (?, ?);";
		// Get the newest account made by this customer
		String getAccSql = "SELECT * FROM Accounts WHERE CustomerId = ? "
				+ "ORDER BY CreatedDate DESC LIMIT 1";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(insertSql);
				PreparedStatement ps2 = conn.prepareStatement(getAccSql);
		){
			ps.setInt(1, a.getCustomerId());
			ps.setString(2, a.getAccountType());
			ps2.setInt(1,a.getCustomerId());
			
			int rowsUpd = ps.executeUpdate();
			if (rowsUpd == 1) {
				try (ResultSet rs = ps2.executeQuery()){
					if (rs.next()) {
						Account returnAcc = mapAccount(rs);
						return returnAcc.getAccountNumber();
					}
				}
			}
		}
		return -1;
	}
	
	//Get an account from an account number
	public Account getAccountByAccNum(long accNum) throws SQLException {
		String sql = "SELECT * FROM Accounts WHERE AccountNumber = ?;";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		) {
			ps.setLong(1, accNum);
			try (ResultSet rs = ps.executeQuery()){
				if(rs.next()) {
					return mapAccount(rs);
				}
			}
		}
		return null;
	}
	
	//Insert a new transaction into the db
	public int createTransaction(Transaction t) throws SQLException {
		String sql = "INSERT INTO Transactions(AccountNumber, TransactionType, Amount, TransactionReference) "
				+ "VALUES (?, ?, ?, ?);";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		) {
			ps.setLong(1, t.getAccount_number());
			ps.setString(2, t.getTransaction_type());
			ps.setDouble(3, t.getAmount());
			ps.setString(4, t.getTransaction_reference());
			int rowsUpd = ps.executeUpdate();
			if (rowsUpd == 1) {
				System.out.println("Successfully created a transaction!");
				return rowsUpd;
			}
		}
		return -1;
	}
	
	//Get an account's balance from a given account number
	public double checkBalanceByAccNum(long accNum) throws SQLException {
		String sql = "SELECT Balance FROM Accounts WHERE AccountNumber=?";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		){
			ps.setLong(1, accNum);
			try (ResultSet rs = ps.executeQuery()){
				// Account number is unique, so this should be fine
				if (rs.next()) {
					return rs.getDouble("Balance");
				}
			}
		}
		return -1.0;
	}
	
	// Update the account to contain the new balance
	// Note that math to calculate the new balance is done in BankOperations
	public int updateAccountBalanceByAccNum(double newBalance, long accNum) throws SQLException {
		String sql = "UPDATE Accounts SET Balance=? WHERE AccountNumber=?";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		){
			ps.setDouble(1,newBalance);
			ps.setLong(2, accNum);
			int rowsUpd = ps.executeUpdate();
			if (rowsUpd == 1) {
				System.out.println("Sucessfully updated account balance!");
				return 1;
			}
		}
		return -1;
	}
	
	//Get all transactions associated with the given accNum
	public List<Transaction> getTransactionHistory(long accNum) throws SQLException {
		String sql = "SELECT * FROM Transactions WHERE AccountNumber=?";
		List<Transaction> transactions = new ArrayList<>();
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		){
			ps.setLong(1, accNum);
			try (ResultSet rs = ps.executeQuery()) {
				while(rs.next()) {
					Transaction t = mapTransaction(rs);
					transactions.add(t);
				}
			}
		}
		return transactions;
	}
	
	//Check if the given email is in the database
	public boolean isEmailInDB(String email) throws SQLException {
		String sql = "SELECT Email FROM Customers WHERE Email=?;";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		){
			ps.setString(1, email);
			try (ResultSet rs = ps.executeQuery()){
				boolean emailPresent = rs.next();
				return emailPresent;
			}
		}
	}
	
	//Check if the given id is in the database
	public boolean customerIdExists(int id) throws SQLException {
		String sql = "SELECT CustomerId FROM Customers WHERE CustomerId=?;";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		){
			ps.setInt(1, id);
			try(ResultSet rs = ps.executeQuery()){
				return rs.next();
			}
		}
	}
	
	//Check if the given accNum is in the database
	public boolean accountNumExists(long accNum) throws SQLException {
		String sql = "SELECT AccountNumber FROM Accounts WHERE AccountNumber=?;";
		try(	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)
		){
			ps.setLong(1, accNum);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}
	
	public List<Account> getAccountsByCustomerId(int custId) throws SQLException{
		String sql = "SELECT * FROM Accounts WHERE CustomerId=?;";
		List<Account> connectedAccounts = new ArrayList<>();
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
		) {
			ps.setInt(1, custId);
			try (ResultSet rs = ps.executeQuery()) {
				while(rs.next()) {
					Account t = mapAccount(rs);
					connectedAccounts.add(t);
				}
			}
		}
		return connectedAccounts;
	}
	
	
	/** HELPER METHODS BELOW THIS POINT **/
	private Customer mapCustomer(ResultSet rs) throws SQLException{
		return new Customer(rs.getInt("CustomerId"),
					rs.getString("CustomerName"),
					rs.getString("Email"),
					rs.getString("Phone"));
		
	}
	
	private Account mapAccount(ResultSet rs) throws SQLException {
		LocalDateTime ldt = convertTimeFromDB(rs.getTimestamp("CreatedDate"));
		if (rs.getString("AccountType").equals("Savings")) {
			return new SavingsAccount(rs.getLong("AccountNumber"),
					rs.getInt("CustomerId"),
					rs.getDouble("Balance"),
					ldt);
		}
		else {
			return new CurrentAccount(rs.getLong("AccountNumber"),
					rs.getInt("CustomerId"),
					rs.getDouble("Balance"),
					ldt);
		}
	}
	
	private Transaction mapTransaction(ResultSet rs) throws SQLException {
		LocalDateTime ldt = convertTimeFromDB(rs.getTimestamp("TransactionDate"));
		return new Transaction(
				rs.getInt("TransactionId"),
				rs.getLong("AccountNumber"),
				rs.getString("TransactionType"),
				rs.getDouble("Amount"),
				rs.getString("TransactionReference"),
				ldt);
	}
	
	private LocalDateTime convertTimeFromDB(Timestamp ts) {
		return ts.toLocalDateTime();
	}
	
	// Gets the highest transaction number from the database
	// Separate from transactionid because transfers will use the same number
	public long getHighestTransactionNum() throws SQLException {
		String sql = "SELECT REGEXP_SUBSTR(TransactionReference, \"[0-9]+\") AS transferNum"
				+ " FROM Transactions ORDER BY transferNum DESC;";
		try (	Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery();
		){
			long nextNum = -1;
			if (rs.next()) {
				nextNum = Long.parseLong(rs.getString(1));
			} else {
				nextNum = 1;
			}
			return nextNum;
		}
	}
	
	private String tRefBuilder(long trRef, long sendingAcc, long receiveAcc) {
		return trRef + ":" + sendingAcc + ":" + receiveAcc;
	}
}
