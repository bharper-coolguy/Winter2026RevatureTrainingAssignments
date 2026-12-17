package com.banking;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.*;
import com.banking.utility.TransactionNumberGenerator;

public class BankOperations {
	DBConnection dbc;
	
	public BankOperations(DBConnection dbc) {
		this.dbc = dbc;
	}
	
	public void createCustomer(Scanner scan) throws InvalidAccountException, SQLException {
		System.out.println("Please enter your name: ");
		String name = scan.nextLine();
		System.out.println("Please enter your email: ");
		String email = scan.nextLine();
		// TODO: Verify entered email is at least possibly real (not required in project specs)
		// Verify entered email is unique
		if (dbc.isEmailInDB(email)) {
			throw new InvalidAccountException("Entered email is already in use!");
		}
		System.out.println("Please enter your phone number: ");
		String phone = scan.nextLine();
		// TODO: Verify entered phone number is at least possibly real (not required in project specs)
		Customer c = new Customer(name, email, phone);
		// Update db
		int id = dbc.createCustomer(c);
		System.out.println("Welcome to our bank, " + c.getCustomer_name() + "!");
		System.out.println("Your id is: " + id);
	}
	
	public void createBankAccount(Scanner scan) throws SQLException, InvalidAccountException {
		String accountType = null;
		int id = verifyId(scan);
		Account acc = null;
		
		boolean infoCorrect = false;
		while (! infoCorrect) {
			System.out.println("Please choose your account type (Savings/Current): ");
			accountType = scan.nextLine().trim().toLowerCase();
			if (accountType.equals("s") || accountType.equals("savings")) {
				infoCorrect = true;
				acc = new SavingsAccount(id);
			} else if (accountType.equals("c") || accountType.equals("current")) {
				acc = new CurrentAccount(id);
				infoCorrect = true;
			} else {
				System.out.println("Please enter savings or current.");
			}
		}
		// Update db
		long accNum = dbc.createAccount(acc);
		System.out.println("Account created! Account number: " + accNum);
	}
	
	public void viewCustomerDetails(Scanner scan) throws SQLException, InvalidAccountException {
		int id = verifyId(scan);
		
		//Pull customer details from db
		Customer c = dbc.getCustomerById(id);
		
		//Display customer details
		System.out.println(c);
		
		//Ask user if they want to see the accounts connected to the customer
		boolean answered = false;
		while (!answered) {
			System.out.println("Do you want to see your connected accounts? (y/n)");
			String answer = scan.nextLine().trim().toLowerCase();
			if(answer.equals("y") || answer.equals("yes")) {
				printConnectedAccountDetails(id);
				answered = true;
			} else if (answer.equals("n") || answer.equals("no")) {
				System.out.println("Ok! Returning to main menu.");
				answered = true;
			} else {
				System.out.println("Please answer (y)es or (n)o.");
			}
				
		}
	}
	
	private void printConnectedAccountDetails(int custId) throws SQLException{
		
		//Retrieve all transactions from db
		List<Account> accounts = dbc.getAccountsByCustomerId(custId);
		
		//Display all transaction information for all transactions
		accounts.stream().forEach(System.out::println);
	}
	
	public void depositMoney(Scanner scan) throws InvalidAccountException, SQLException {
		long accNum = verifyAccountNum(scan);
		
		double amount = verifyDeposit(scan);
		
		//Get current balance from db
		double balance = dbc.checkBalanceByAccNum(accNum);
		double newBalance = balance + amount;
		
		//Update account balance
		dbc.updateAccountBalanceByAccNum(newBalance, accNum);
		
		//Make a Transaction containing everything to upload to db
		Transaction deposit = new Transaction(accNum, "DEPOSIT", amount, tRefBuilder("LOCAL", Long.toString(accNum)));
		
		//Send the transaction to the database
		dbc.createTransaction(deposit);
		
		//Print confirmation message
		System.out.println("Confirmed deposit of $" + amount + " into account #" + accNum);
	}
	
	public void withdrawMoney(Scanner scan) throws InvalidAccountException, InsufficientBalanceException, SQLException {
		long accNum = verifyAccountNum(scan);
		
		double amount = verifyWithdraw(scan, accNum);
		
		//Get current balance from db
		double balance = dbc.checkBalanceByAccNum(accNum);
		double newBalance = balance - amount;
		
		//Update account balance
		dbc.updateAccountBalanceByAccNum(newBalance, accNum);
		
		//Make a Transaction to return to Main
		Transaction t = new Transaction(accNum, "WITHDRAWAL", amount, tRefBuilder(Long.toString(accNum),"LOCAL"));
		
		//Send the transaction to the db
		dbc.createTransaction(t);
		
		//Print confirmation message
		System.out.println("Confirmed withdrawal of $" + amount + " from account #" + accNum);
	}

	public void checkBalance(Scanner scan) throws InvalidAccountException, SQLException {
		long accNum = verifyAccountNum(scan);
		
		//Get current balance for the given account number from db
		double balance = dbc.checkBalanceByAccNum(accNum);
		//Print the balance prettily
		System.out.println("\nCurrent Account Balance: $" + balance);
	}
	
	public void transferMoney(Scanner scan) throws InsufficientBalanceException, InvalidAccountException, SQLException {
		System.out.println("Enter account # for the sending account: ");
		long sendNum = verifyAccountNum(scan);
		
		System.out.println("Enter account # for the receiving account: ");
		long receiveNum = verifyAccountNum(scan);
		
		//Check that the account numbers aren't the same!
		if (sendNum == receiveNum) {
			throw new InvalidAccountException("Account numbers can't be the same for a transfer!");
		}
		
		double amount = verifyTransfer(scan, sendNum);
		
		Transaction transfer = dbc.executeTransfer(sendNum, receiveNum, amount);
		System.out.println(transfer);
	}
	
	public void viewHistory(Scanner scan) throws InvalidAccountException, SQLException {
		long accNum = verifyAccountNum(scan);
		
		//Retrieve all transactions from db
		List<Transaction> history = dbc.getTransactionHistory(accNum);
		
		//Display all transaction information for all transactions
		history.stream().forEach(System.out::println);
		// Eat the extra input:
		scan.nextLine();
	}
	
	/**Helper methods below this point**/
	
	private int verifyId(Scanner scan) throws SQLException, InvalidAccountException {
		int id = -1;
		boolean infoCorrect = false;
		
		while (! infoCorrect) {
			try {
				System.out.println("Please enter your customer ID: ");
				id = scan.nextInt();
				//Check db that the entered id is valid
				if(dbc.customerIdExists(id)) {
					infoCorrect = true;
				} else {
					System.out.println("Entered ID number doesn't exist!");
					throw new InvalidAccountException("Invalid Customer ID!");
				}
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid customer ID.");
			}
		}
		scan.nextLine();
		return id;
	}
	
	private long verifyAccountNum(Scanner scan) throws InvalidAccountException, SQLException {
		long accNum = -1;
		boolean infoCorrect = false;
		
		while (! infoCorrect) {
			try {
				System.out.println("Please enter your account number: ");
				accNum = scan.nextLong();
				//Check db that the entered account number is valid
				if(dbc.accountNumExists(accNum)) {
					infoCorrect = true;
				} else {
					System.out.println("Entered account number doesn't exist!");
					System.out.println("Returning user to main menu...");
					throw new InvalidAccountException("Entered account number doesn't exist!");
				}
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid account number.");
			}
		}
		
		return accNum;
	}
	
	private double verifyDeposit(Scanner scan) throws SQLException {
		double amount = -1;
		boolean infoCorrect = false;
		
		while(!infoCorrect) {
			try {
				System.out.println("Please enter the amount to deposit: ");
				amount = scan.nextDouble();
				if (amount <= 0) {
					System.out.println("Please enter a positive and non-zero amount.");
				} else {
					infoCorrect=true;
				}
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid number.");
			}
		}
		return amount;
	}
	
	private double verifyWithdraw(Scanner scan, long accountNo) throws InsufficientBalanceException, SQLException {
		double amount = -1;
		boolean infoCorrect = false;
		
		while (!infoCorrect) {
			try {
				System.out.println("Please enter the amount to withdraw: ");
				amount = scan.nextDouble();
				if (amount <= 0) {
					System.out.println("Please enter a positive and non-zero amount.");
				} else if (!withdrawalWithinBalance(amount, accountNo)) {
					throw new InsufficientBalanceException("Insufficient money in account.");
				} else {
					infoCorrect = true;
				}
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid number.");
			}
		}
		return amount;
	}
	
	private boolean withdrawalWithinBalance(double amount, long accNum) throws InsufficientBalanceException, SQLException {
		//Check db for whether or not the amount being withdrawn is actually
		// available.
		Account acc = dbc.getAccountByAccNum(accNum);
		if (amount > (acc.getBalance() - acc.getMinimumBalance())){
			return false;
		}
		return true;
	}
	
	private double verifyTransfer(Scanner scan, long accountNo) throws InsufficientBalanceException, SQLException {
		double amount = -1;
		
		boolean infoCorrect = false;
		
		while(!infoCorrect) {
			try {
				System.out.println("Please enter the amount to transfer: ");
				amount = scan.nextDouble();
				if (amount <= 0) {
					System.out.println("Please enter a positive and non-zero amount.");
				} else if (!withdrawalWithinBalance(amount, accountNo)) {
					System.out.println("You cannot transfer more money than you have in your account");
					throw new InsufficientBalanceException("Insufficient balance in account!");
				} else {
					infoCorrect = true;
				}
			} catch (NumberFormatException e) {
				System.out.println("Please enter a valid number.");
			}
		}
		return amount;
	}
	
	private String tRefBuilder(String sendingAcc, String receiveAcc) {
		return TransactionNumberGenerator.getNextTransaction() + ":" + sendingAcc + ":" + receiveAcc;
	}

}
