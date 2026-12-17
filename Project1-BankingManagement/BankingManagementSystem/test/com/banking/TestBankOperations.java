package com.banking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.TransactionNumberGenerator;

public class TestBankOperations {
	/** All success tests and supporting code are hand-written.
	 * Other tests (below the next comment formatted like this)
	 * are LLM-generated, and prompts will be included in the resources folder.
	 **/
	
	private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
	private final PrintStream originalOut = System.out;
	
	private final String testFilesLocation = "resources/BankOpsTestFiles/";
	
	@Mock
	private DBConnection dbc;
	
	
	@InjectMocks
	private static BankOperations bankOps;

	// This stack overflow: https://stackoverflow.com/questions/1119385/junit-test-for-system-out-println
	// was very helpful for reading output for testing.
	@BeforeEach
	public void setUpBankOps() {
		MockitoAnnotations.openMocks(this);
		bankOps = new BankOperations(dbc);
		System.setOut(new PrintStream(outContent));
		outContent.reset();
	}
	
	@AfterEach
	public void tearDownOut() {
		System.setOut(originalOut);
	}
	
	@Test
	void testCreateCustomerSuccess() {
		//Set up database response mock
		int expectedID = 1;
		
		//Scanning hard-coded test files (not ideal, but it will work)
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCreateCustomer.txt"))){
			// Set up mocks
			when(dbc.createCustomer(any(Customer.class))).thenReturn(expectedID);
			when(dbc.isEmailInDB(anyString())).thenReturn(false);
			
			// Run 
			bankOps.createCustomer(scan);
			
			//Check output is correct
			String expectedOutput = "Please enter your name: \r\n"
					+ "Please enter your email: \r\n"
					+ "Please enter your phone number: \r\n"
					+ "Welcome to our bank, Test!\r\n"
					+ "Your id is: 1\r\n";
			assertEquals(expectedOutput, outContent.toString());
			
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (InvalidAccountException e) {
			// Note that dbc is being mocked, so this should never happen.
			assertTrue(false, "Entered Account doesn't exist!");
		} catch (SQLException e) {
			// Note that dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		}
				
	}
	
	@Test
	void testCreateSavingsAccountSuccess() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCreateAccount.txt"))){
			// Set up mocks
			when(dbc.customerIdExists(anyInt())).thenReturn(true);
			when(dbc.createAccount(any(Account.class))).thenReturn(1L);
			
			bankOps.createBankAccount(scan);
			
			String expectedOutput = "Please enter your customer ID: \r\n"
					+ "Please choose your account type (Savings/Current): \r\n"
					+ "Account created! Account number: 1\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note that dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	void testCreateCurrentAccountSuccess() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCreateCurrentAccount.txt"))){
			// Set up mocks
			when(dbc.customerIdExists(anyInt())).thenReturn(true);
			when(dbc.createAccount(any(Account.class))).thenReturn(1L);
			
			bankOps.createBankAccount(scan);
			
			String expectedOutput = "Please enter your customer ID: \r\n"
					+ "Please choose your account type (Savings/Current): \r\n"
					+ "Account created! Account number: 1\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note that dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	void testViewCustomerDetailsSuccess() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Customer c = new Customer(1, "Test", "test@test.com", "1234567890");
		Account a1 = new SavingsAccount(1L, 1, 25000.50,t1);
		Account a2 = new CurrentAccount(2L, 1, 5000.25, t1);
		List<Account> accounts = new ArrayList<>();
		accounts.add(a1);
		accounts.add(a2);
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTViewCustomerDetails.txt"))) {
			when(dbc.customerIdExists(anyInt())).thenReturn(true);
			when(dbc.getCustomerById(1)).thenReturn(c);
			when(dbc.getAccountsByCustomerId(1)).thenReturn(accounts);
			
			bankOps.viewCustomerDetails(scan);
			
			String expectedOutput = "Please enter your customer ID: \r\n"
					+ "Customer # 1 Details:\n"
					+ "  Name on File: Test\n"
					+ "  Email on File: test@test.com\n"
					+ "  Phone on File: 1234567890\r\n"
					+ "Do you want to see your connected accounts? (y/n)\r\n"
					+ "Account # 0000001 Details: \n"
					+ "  Balance: $ 25000.5\n"
					+ "  Owner ID: 1\n"
					+ "  Account Type: Savings\n"
					+ "  Minimum Balance: 100.0\r\n"
					+ "Account # 0000002 Details: \n"
					+ "  Balance: $ 5000.25\n"
					+ "  Owner ID: 1\n"
					+ "  Account Type: Current\n"
					+ "  Minimum Balance: 0.0\r\n";
			assertEquals(expectedOutput, outContent.toString());
			
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note that dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	@Test
	void testViewCustomerDetailsShortSuccess() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Customer c = new Customer(1, "Test", "test@test.com", "1234567890");
		Account a1 = new SavingsAccount(1L, 1, 25000.50,t1);
		Account a2 = new CurrentAccount(2L, 1, 5000.25, t1);
		List<Account> accounts = new ArrayList<>();
		accounts.add(a1);
		accounts.add(a2);
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTViewCustomerDetailsShort.txt"))) {
			when(dbc.customerIdExists(anyInt())).thenReturn(true);
			when(dbc.getCustomerById(1)).thenReturn(c);
			when(dbc.getAccountsByCustomerId(1)).thenReturn(accounts);
			
			bankOps.viewCustomerDetails(scan);
			
			String expectedOutput = "Please enter your customer ID: \r\n"
					+ "Customer # 1 Details:\n"
					+ "  Name on File: Test\n"
					+ "  Email on File: test@test.com\n"
					+ "  Phone on File: 1234567890\r\n"
					+ "Do you want to see your connected accounts? (y/n)\r\n"
					+ "Please answer (y)es or (n)o.\r\n"
					+ "Do you want to see your connected accounts? (y/n)\r\n"
					+ "Ok! Returning to main menu.\r\n";
			assertEquals(expectedOutput, outContent.toString());
			
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note that dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	
	// Used https://stackoverflow.com/questions/21105403/mocking-static-methods-with-mockito for mocking a static method
	@Test
	void testDepositMoneySuccess() {
		try(Scanner scan = new Scanner(new File(testFilesLocation + "TESTDepositMoney.txt"));
				MockedStatic<TransactionNumberGenerator> tng = mockStatic(TransactionNumberGenerator.class)) {
			
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.checkBalanceByAccNum(1L)).thenReturn(15000.55);
			when(dbc.updateAccountBalanceByAccNum(16000.55, 1L)).thenReturn(1);
			when(dbc.createTransaction(any(Transaction.class))).thenReturn(1);
			tng.when(TransactionNumberGenerator::getNextTransaction).thenReturn(1L);
			//https://stackoverflow.com/questions/1142837/verify-object-attribute-value-with-mockito was very helpful.
			ArgumentCaptor<Transaction> depositCapture = ArgumentCaptor.forClass(Transaction.class);
			
			bankOps.depositMoney(scan);
			// Check that bankOps tried to create a Transaction for the db
			verify(dbc).createTransaction(depositCapture.capture());
			
			// Check that the created Transaction has the correct values
			assertEquals(1L, depositCapture.getValue().getAccount_number());
			assertEquals("DEPOSIT", depositCapture.getValue().getTransaction_type());
			assertEquals(1000.00, depositCapture.getValue().getAmount());
			assertEquals("1:LOCAL:1", depositCapture.getValue().getTransaction_reference());

			String expectedOutput = "Please enter your account number: \r\n"
					+ "Please enter the amount to deposit: \r\n"
					+ "Confirmed deposit of $1000.0 into account #1\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "InvalidAccountException thrown!");
		}
	}
	
	@Test
	void testWithdrawMoneySuccess() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Account acc = new CurrentAccount(1L, 1, 15000.00, t1);
		
		
		try(Scanner scan = new Scanner(new File(testFilesLocation + "TESTWithdrawMoney.txt"));
				MockedStatic<TransactionNumberGenerator> tng = mockStatic(TransactionNumberGenerator.class)) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.checkBalanceByAccNum(1L)).thenReturn(15000.0);
			when(dbc.updateAccountBalanceByAccNum(14000.0, 1L)).thenReturn(1);
			when(dbc.createTransaction(any(Transaction.class))).thenReturn(1);
			when(dbc.getAccountByAccNum(1L)).thenReturn(acc);
			tng.when(TransactionNumberGenerator::getNextTransaction).thenReturn(1L);
			//https://stackoverflow.com/questions/1142837/verify-object-attribute-value-with-mockito was very helpful.
			ArgumentCaptor<Transaction> withdrawCapture = ArgumentCaptor.forClass(Transaction.class);
			
			bankOps.withdrawMoney(scan);
			// Check that bankOps tried to create a Transaction to send to dbc
			verify(dbc).createTransaction(withdrawCapture.capture());
			
			// Check that the values sent to dbc are correct
			assertEquals(1L, withdrawCapture.getValue().getAccount_number());
			assertEquals("WITHDRAWAL", withdrawCapture.getValue().getTransaction_type());
			assertEquals(1000.00, withdrawCapture.getValue().getAmount());
			assertEquals("1:1:LOCAL", withdrawCapture.getValue().getTransaction_reference());
			
			String expectedOutput = "Please enter your account number: \r\n"
					+ "Please enter the amount to withdraw: \r\n"
					+ "Confirmed withdrawal of $1000.0 from account #1\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "InvalidAccountException thrown!");
		} catch (InsufficientBalanceException e) {
			// Note: dbc is being mocked, so this should never happen
			assertTrue(false, "InsufficientBalanceException thrown!");
		}
	}
	
	@Test
	void testCheckBalanceSuccess() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCheckBalance.txt"))) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.checkBalanceByAccNum(1)).thenReturn(15000.00);
			
			bankOps.checkBalance(scan);
			
			String expectedOutput = "Please enter your account number: \r\n"
					+ "\n"
					+ "Current Account Balance: $15000.0\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "SQLException thrown!");
		} catch (InvalidAccountException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "InvalidAccountException thrown!");
		}
	}
	
	@Test
	void testTransferMoneySuccess() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Account acc = new CurrentAccount(1L, 1, 10000.00, t1);
		Transaction tr = new Transaction(1, 1L, "Transfer", 1500.00, "1:1:2", t1);
		
		try(Scanner scan = new Scanner(new File(testFilesLocation + "TESTTransferMoney.txt"));
				MockedStatic<TransactionNumberGenerator> tng = mockStatic(TransactionNumberGenerator.class)) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.accountNumExists(2L)).thenReturn(true);
			when(dbc.getAccountByAccNum(1L)).thenReturn(acc);
			when(dbc.executeTransfer(1L, 2L, 1500.00)).thenReturn(tr);
			tng.when(TransactionNumberGenerator::getNextTransaction).thenReturn(1L);
			
			
			bankOps.transferMoney(scan);
			
			String expectedOutput = "Enter account # for the sending account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Enter account # for the receiving account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Please enter the amount to transfer: \r\n"
					+ "Transaction # 1 Details:\n"
					+ "  Amount: 1500.0\n"
					+ "  Transaction Type: Transfer\n"
					+ "  Sending Account #: 0000001\n"
					+ "  Receiving Account #: 0000002\n"
					+ "  Transaction Reference #: 1\n"
					+ "  Transaction Date: 2026-06-15T12:30\r\n";
			assertEquals(expectedOutput, outContent.toString());
			
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "SQLException thrown!");
		} catch (InsufficientBalanceException e) {
			// Note: dbc is being mocked, so this should never happen.
			assertTrue(false, "InsufficientBalanceException thrown!");
		} catch (InvalidAccountException e) {
			// Note: dbc is being mocked, so this should never happen
			assertTrue(false, "InvalidAccountException thrown!");
		}
	}
	
	@Test
	void testViewHistorySuccess() {
		ArrayList<Transaction> history = new ArrayList<>();
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		LocalDateTime t2 = LocalDateTime.of(2026, 6, 20, 13, 13);
		LocalDateTime t3 = LocalDateTime.of(2026, 7, 1, 7, 30);
		history.add(new Transaction(1, 1L, "DEPOSIT", 100000, "1:LOCAL:1", t1));
		history.add(new Transaction(5, 1L, "TRANSFER", 500.25, "5:2:1", t2));
		history.add(new Transaction(12, 1L, "WITHDRAWAL", 25.30, "11:1:LOCAL", t3));
		
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTViewHistory.txt"))) {
			when(dbc.getTransactionHistory(1L)).thenReturn(history);
			when(dbc.accountNumExists(1L)).thenReturn(true);
			bankOps.viewHistory(scan);
			
			String expectedOutput = "Please enter your account number: \r\n"
					+ "Transaction # 1 Details:\n"
					+ "  Amount: 100000.0\n"
					+ "  Transaction Type: DEPOSIT\n"
					+ "  Sending Account #: 00LOCAL\n"
					+ "  Receiving Account #: 0000001\n"
					+ "  Transaction Reference #: 1\n"
					+ "  Transaction Date: 2026-06-15T12:30\r\n"
					+ "Transaction # 5 Details:\n"
					+ "  Amount: 500.25\n"
					+ "  Transaction Type: TRANSFER\n"
					+ "  Sending Account #: 0000002\n"
					+ "  Receiving Account #: 0000001\n"
					+ "  Transaction Reference #: 5\n"
					+ "  Transaction Date: 2026-06-20T13:13\r\n"
					+ "Transaction # 12 Details:\n"
					+ "  Amount: 25.3\n"
					+ "  Transaction Type: WITHDRAWAL\n"
					+ "  Sending Account #: 0000001\n"
					+ "  Receiving Account #: 00LOCAL\n"
					+ "  Transaction Reference #: 11\n"
					+ "  Transaction Date: 2026-07-01T07:30\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			// This should never happen, dbc is being mocked
			assertTrue(false, "SQL Exception thrown!");
		} catch (InvalidAccountException e) {
			// This should never happen, dbc is being mocked
			assertTrue(false, "InvalidAccountException!");
		}
	}

	/** 
	 * LLM generated tests start here.
	 * Prompt used: Generate JUnit tests for failure conditions in 
	 * BankOperations.java using Mockito, as demonstrated in the 
	 * already written code in TestBankOperations.java. 
	 * TESTTransferMoney.txt is an example of the hard-coded test 
	 * cases, with this one being used in testTransferMoneySuccess(). 
	 * Please follow the same format in writing additional tests.
	 **/
	// Note: I did need to fix the code the LLM provided. It was
	// generated with several errors.
	
	@Test
	void testCreateCustomerDuplicateEmailFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCreateCustomerDuplicateEmail.txt"))) {
			when(dbc.isEmailInDB("test@test.com")).thenReturn(true);

			assertThrows(InvalidAccountException.class,
					() -> bankOps.createCustomer(scan));

			String expectedOutput =
					"Please enter your name: \r\n"
					+ "Please enter your email: \r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testCreateAccountInvalidCustomerFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCreateAccountInvalidCustomer.txt"))) {
			when(dbc.customerIdExists(999)).thenReturn(false);
			// Another point where I had to add a line.
			when(dbc.customerIdExists(1)).thenReturn(true);

			assertThrows(InvalidAccountException.class, () -> bankOps.createBankAccount(scan));

			String expectedOutput =
					"Please enter your customer ID: \r\n"
					+ "Entered ID number doesn't exist!\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testViewCustomerDetailsInvalidCustomerFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTViewCustomerDetailsInvalid.txt"))) {
			when(dbc.customerIdExists(999)).thenReturn(false);
			//Copilot made a note that this test would throw an error, so I needed to add this.
			when(dbc.customerIdExists(1)).thenReturn(true);

			assertThrows(InvalidAccountException.class, ()-> bankOps.viewCustomerDetails(scan));

			String expectedOutput =
					"Please enter your customer ID: \r\n"
					+ "Entered ID number doesn't exist!\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testDepositInvalidAccountFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTDepositInvalidAccount.txt"))) {
			when(dbc.accountNumExists(999L)).thenReturn(false);
			
			assertThrows(InvalidAccountException.class,
					() -> bankOps.depositMoney(scan));

			String expectedOutput =
					"Please enter your account number: \r\n"
					+ "Entered account number doesn't exist!\r\n"
					+ "Returning user to main menu...\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testDepositZeroAmountFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTDepositZero.txt"));
				MockedStatic<TransactionNumberGenerator> tng = mockStatic(TransactionNumberGenerator.class)) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			tng.when(TransactionNumberGenerator::getNextTransaction).thenReturn(1L);

			bankOps.depositMoney(scan);

			String expectedOutput =
					"Please enter your account number: \r\n"
					+ "Please enter the amount to deposit: \r\n"
					+ "Please enter a positive and non-zero amount.\r\n"
					+ "Please enter the amount to deposit: \r\n"
					+ "Confirmed deposit of $100.0 into account #1\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		} catch (InvalidAccountException e) {
			assertTrue(false, "InvalidAccountException thrown!");
		}
	}

	@Test
	void testWithdrawInvalidAccountFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTWithdrawInvalidAccount.txt"));
				MockedStatic<TransactionNumberGenerator> tng = mockStatic(TransactionNumberGenerator.class)) {
			when(dbc.accountNumExists(999L)).thenReturn(false);

			assertThrows(InvalidAccountException.class,
					() -> bankOps.withdrawMoney(scan));

			String expectedOutput =
					"Please enter your account number: \r\n"
					+ "Entered account number doesn't exist!\r\n"
					+ "Returning user to main menu...\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testWithdrawInsufficientBalanceFailure() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Account acc = new SavingsAccount(1L, 1, 150.0, t1);

		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTWithdrawInsufficient.txt"))) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.getAccountByAccNum(1L)).thenReturn(acc);

			assertThrows(InsufficientBalanceException.class,
					() -> bankOps.withdrawMoney(scan));

			String expectedOutput =
					"Please enter your account number: \r\n"
					+ "Please enter the amount to withdraw: \r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testCheckBalanceInvalidAccountFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTCheckBalanceInvalid.txt"))) {
			when(dbc.accountNumExists(999L)).thenReturn(false);

			assertThrows(InvalidAccountException.class,
					() -> bankOps.checkBalance(scan));

			String expectedOutput =
					"Please enter your account number: \r\n"
					+ "Entered account number doesn't exist!\r\n"
					+ "Returning user to main menu...\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testTransferSameAccountFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTTransferSameAccount.txt"))) {
			when(dbc.accountNumExists(1L)).thenReturn(true);

			assertThrows(InvalidAccountException.class,
					() -> bankOps.transferMoney(scan));

			String expectedOutput =
					"Enter account # for the sending account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Enter account # for the receiving account: \r\n"
					+ "Please enter your account number: \r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testTransferInvalidReceivingAccountFailure() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Transaction transfer = new Transaction(1, 1L, "TRANSFER", 100, "1:1:2", t1);
		Account sender = new CurrentAccount(1L, 1, 5000.00, t1);
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTTransferInvalidReceiving.txt"))) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.accountNumExists(999L)).thenReturn(false);
			when(dbc.accountNumExists(2L)).thenReturn(true);
			when(dbc.executeTransfer(1L, 2L, 100)).thenReturn(transfer);
			when(dbc.getAccountByAccNum(1L)).thenReturn(sender);
			assertThrows(InvalidAccountException.class, () -> bankOps.transferMoney(scan));

			String expectedOutput =
					"Enter account # for the sending account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Enter account # for the receiving account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Entered account number doesn't exist!\r\n"
					+ "Returning user to main menu...\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testTransferInsufficientBalanceFailure() {
		LocalDateTime t1 = LocalDateTime.of(2026, 6, 15, 12, 30);
		Account acc = new SavingsAccount(1L, 1, 150.0, t1);

		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTTransferInsufficient.txt"))) {
			when(dbc.accountNumExists(1L)).thenReturn(true);
			when(dbc.accountNumExists(2L)).thenReturn(true);
			when(dbc.getAccountByAccNum(1L)).thenReturn(acc);

			assertThrows(InsufficientBalanceException.class,
					() -> bankOps.transferMoney(scan));

			String expectedOutput =
					"Enter account # for the sending account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Enter account # for the receiving account: \r\n"
					+ "Please enter your account number: \r\n"
					+ "Please enter the amount to transfer: \r\n"
					+ "You cannot transfer more money than you have in your account\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}

	@Test
	void testViewHistoryInvalidAccountFailure() {
		try (Scanner scan = new Scanner(new File(testFilesLocation + "TESTViewHistoryInvalid.txt"))) {
			when(dbc.accountNumExists(999L)).thenReturn(false);

			assertThrows(InvalidAccountException.class,
					() -> bankOps.viewHistory(scan));

			String expectedOutput =
					"Please enter your account number: \r\n"
					+ "Entered account number doesn't exist!\r\n"
					+ "Returning user to main menu...\r\n";
			assertEquals(expectedOutput, outContent.toString());
		} catch (FileNotFoundException e) {
			assertTrue(false, "Test file not found!");
		} catch (SQLException e) {
			assertTrue(false, "SQLException thrown!");
		}
	}
}
