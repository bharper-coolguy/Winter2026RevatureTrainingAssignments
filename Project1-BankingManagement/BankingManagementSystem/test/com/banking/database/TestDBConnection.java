package com.banking.database;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Savepoint;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;

class TestDBConnection {
	private Connection connection;
	private PreparedStatement statement;
	private DBConnection db;

	private final Timestamp timestamp =
			Timestamp.valueOf(LocalDateTime.of(2026, 6, 15, 12, 30));

	@BeforeEach
	void setUp() throws SQLException {
		connection = mock(Connection.class);
		statement = mock(PreparedStatement.class);
		db = spy(new DBConnection());

		doReturn(connection).when(db).getConnection();
		when(connection.prepareStatement(anyString())).thenReturn(statement);
	}

	private ResultSet oneRow() throws SQLException {
		ResultSet rs = mock(ResultSet.class);
		when(rs.next()).thenReturn(true, false);
		return rs;
	}

	private ResultSet noRows() throws SQLException {
		ResultSet rs = mock(ResultSet.class);
		when(rs.next()).thenReturn(false);
		return rs;
	}

	private void stubCustomer(ResultSet rs) throws SQLException {
		when(rs.getInt("CustomerId")).thenReturn(7);
		when(rs.getString("CustomerName")).thenReturn("Test User");
		when(rs.getString("Email")).thenReturn("test@example.com");
		when(rs.getString("Phone")).thenReturn("1234567890");
	}

	private void stubAccount(ResultSet rs, String type) throws SQLException {
		when(rs.getTimestamp("CreatedDate")).thenReturn(timestamp);
		when(rs.getString("AccountType")).thenReturn(type);
		when(rs.getLong("AccountNumber")).thenReturn(123L);
		when(rs.getInt("CustomerId")).thenReturn(7);
		when(rs.getDouble("Balance")).thenReturn(500.0);
	}

	private void stubTransaction(ResultSet rs) throws SQLException {
		when(rs.getTimestamp("TransactionDate")).thenReturn(timestamp);
		when(rs.getInt("TransactionId")).thenReturn(9);
		when(rs.getLong("AccountNumber")).thenReturn(123L);
		when(rs.getString("TransactionType")).thenReturn("DEPOSIT");
		when(rs.getDouble("Amount")).thenReturn(250.0);
		when(rs.getString("TransactionReference")).thenReturn("8:LOCAL:123");
	}

	@Test
	void getConnectionReturnsConnection() throws SQLException {
		Connection expected = mock(Connection.class);

		try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
			driverManager.when(() -> DriverManager.getConnection(
					anyString(), anyString(), anyString())).thenReturn(expected);

			assertSame(expected, new DBConnection().getConnection());
		}
	}

	@Test
	void getConnectionReturnsNullWhenDriverManagerReturnsNull() throws SQLException {
		try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
			driverManager.when(() -> DriverManager.getConnection(
					anyString(), anyString(), anyString())).thenReturn(null);

			assertNull(new DBConnection().getConnection());
		}
	}

	@Test
	void getConnectionReturnsNullWhenDriverManagerThrows() throws SQLException {
		try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
			driverManager.when(() -> DriverManager.getConnection(
					anyString(), anyString(), anyString()))
					.thenAnswer(invocation -> {throw new SQLException("connection failed"); });

			assertNull(new DBConnection().getConnection());
		}
	}

	@Test
	void createCustomerReturnsGeneratedId() throws SQLException {
		when(statement.executeUpdate()).thenReturn(1);
		ResultSet rs = oneRow();
		stubCustomer(rs);
		when(statement.executeQuery()).thenReturn(rs);

		assertEquals(7, db.createCustomer(
				new Customer("Test User", "test@example.com", "1234567890")));
	}

	@Test
	void createCustomerReturnsMinusOneWhenInsertDoesNotAffectRow() throws SQLException {
		when(statement.executeUpdate()).thenReturn(0);

		assertEquals(-1, db.createCustomer(
				new Customer("Test User", "test@example.com", "1234567890")));
	}

	@Test
	void createCustomerReturnsMinusOneWhenInsertedCustomerCannotBeRetrieved()
			throws SQLException {
		when(statement.executeUpdate()).thenReturn(1);
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertEquals(-1, db.createCustomer(
				new Customer("Test User", "test@example.com", "1234567890")));
	}

	@Test
	void getCustomerByIdReturnsCustomer() throws SQLException {
		ResultSet rs = oneRow();
		stubCustomer(rs);
		when(statement.executeQuery()).thenReturn(rs);

		Customer customer = db.getCustomerById(7);

		assertNotNull(customer);
		assertEquals(7, customer.getCustomer_id());
		assertEquals("Test User", customer.getCustomer_name());
	}

	@Test
	void getCustomerByIdReturnsNullWhenNotFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertNull(db.getCustomerById(99));
	}

	@Test
	void createAccountReturnsAccountNumber() throws SQLException {
		when(statement.executeUpdate()).thenReturn(1);
		ResultSet rs = oneRow();
		stubAccount(rs, "Savings");
		when(statement.executeQuery()).thenReturn(rs);

		assertEquals(123L, db.createAccount(new SavingsAccount(7)));
	}

	@Test
	void createAccountReturnsMinusOneWhenInsertFails() throws SQLException {
		when(statement.executeUpdate()).thenReturn(0);

		assertEquals(-1L, db.createAccount(new SavingsAccount(7)));
	}

	@Test
	void createAccountReturnsMinusOneWhenInsertedAccountCannotBeRetrieved()
			throws SQLException {
		when(statement.executeUpdate()).thenReturn(1);
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertEquals(-1L, db.createAccount(new SavingsAccount(7)));
	}

	@Test
	void getAccountByAccNumMapsSavingsAccount() throws SQLException {
		ResultSet rs = oneRow();
		stubAccount(rs, "Savings");
		when(statement.executeQuery()).thenReturn(rs);

		Account account = db.getAccountByAccNum(123L);

		assertInstanceOf(SavingsAccount.class, account);
		assertEquals(123L, account.getAccountNumber());
		assertEquals(500.0, account.getBalance());
	}

	@Test
	void getAccountByAccNumMapsCurrentAccount() throws SQLException {
		ResultSet rs = oneRow();
		stubAccount(rs, "Current");
		when(statement.executeQuery()).thenReturn(rs);

		assertInstanceOf(CurrentAccount.class, db.getAccountByAccNum(123L));
	}

	@Test
	void getAccountByAccNumReturnsNullWhenNotFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertNull(db.getAccountByAccNum(99L));
	}

	@Test
	void createTransactionReturnsOneWhenInserted() throws SQLException {
		when(statement.executeUpdate()).thenReturn(1);

		assertEquals(1, db.createTransaction(
				new Transaction(123L, "DEPOSIT", 250.0, "8:LOCAL:123")));
	}

	@Test
	void createTransactionReturnsMinusOneWhenInsertFails() throws SQLException {
		when(statement.executeUpdate()).thenReturn(0);

		assertEquals(-1, db.createTransaction(
				new Transaction(123L, "DEPOSIT", 250.0, "8:LOCAL:123")));
	}

	@Test
	void checkBalanceReturnsBalanceWhenFound() throws SQLException {
		ResultSet rs = oneRow();
		when(rs.getDouble("Balance")).thenReturn(500.0);
		when(statement.executeQuery()).thenReturn(rs);

		assertEquals(500.0, db.checkBalanceByAccNum(123L));
	}

	@Test
	void checkBalanceReturnsMinusOneWhenNotFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertEquals(-1.0, db.checkBalanceByAccNum(99L));
	}

	@Test
	void updateAccountBalanceReturnsOneWhenUpdated() throws SQLException {
		when(statement.executeUpdate()).thenReturn(1);

		assertEquals(1, db.updateAccountBalanceByAccNum(600.0, 123L));
	}

	@Test
	void updateAccountBalanceReturnsMinusOneWhenNoRowUpdated() throws SQLException {
		when(statement.executeUpdate()).thenReturn(0);

		assertEquals(-1, db.updateAccountBalanceByAccNum(600.0, 123L));
	}

	@Test
	void getTransactionHistoryMapsRows() throws SQLException {
		ResultSet rs = mock(ResultSet.class);
		when(rs.next()).thenReturn(true, false);
		stubTransaction(rs);
		when(statement.executeQuery()).thenReturn(rs);

		var history = db.getTransactionHistory(123L);

		assertEquals(1, history.size());
		assertEquals(9, history.get(0).getTransaction_id());
		assertEquals("DEPOSIT", history.get(0).getTransaction_type());
	}

	@Test
	void getTransactionHistoryReturnsEmptyListWhenNoRows() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertTrue(db.getTransactionHistory(123L).isEmpty());
	}

	@Test
	void isEmailInDBReturnsTrueWhenFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> oneRow());

		assertTrue(db.isEmailInDB("test@example.com"));
	}

	@Test
	void isEmailInDBReturnsFalseWhenNotFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertFalse(db.isEmailInDB("missing@example.com"));
	}

	@Test
	void customerIdExistsReturnsTrueWhenFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> oneRow());

		assertTrue(db.customerIdExists(7));
	}

	@Test
	void customerIdExistsReturnsFalseWhenNotFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertFalse(db.customerIdExists(99));
	}

	@Test
	void accountNumExistsReturnsTrueWhenFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> oneRow());

		assertTrue(db.accountNumExists(123L));
	}

	@Test
	void accountNumExistsReturnsFalseWhenNotFound() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertFalse(db.accountNumExists(99L));
	}

	@Test
	void getAccountsByCustomerIdMapsSavingsAndCurrentAccounts() throws SQLException {
		ResultSet rs = mock(ResultSet.class);
		when(rs.next()).thenReturn(true, true, false);
		when(rs.getTimestamp("CreatedDate")).thenReturn(timestamp, timestamp);
		when(rs.getString("AccountType")).thenReturn("Savings", "Current");
		when(rs.getLong("AccountNumber")).thenReturn(123L, 456L);
		when(rs.getInt("CustomerId")).thenReturn(7, 7);
		when(rs.getDouble("Balance")).thenReturn(500.0, 800.0);
		when(statement.executeQuery()).thenReturn(rs);

		var accounts = db.getAccountsByCustomerId(7);

		assertEquals(2, accounts.size());
		assertInstanceOf(SavingsAccount.class, accounts.get(0));
		assertInstanceOf(CurrentAccount.class, accounts.get(1));
	}

	@Test
	void getAccountsByCustomerIdReturnsEmptyListWhenNoRows() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertTrue(db.getAccountsByCustomerId(7).isEmpty());
	}

	@Test
	void getHighestTransactionNumReturnsNumberFromDatabase() throws SQLException {
		ResultSet rs = oneRow();
		when(rs.getString(1)).thenReturn("42");
		when(statement.executeQuery()).thenReturn(rs);

		assertEquals(42L, db.getHighestTransactionNum());
	}

	@Test
	void getHighestTransactionNumReturnsOneWhenDatabaseIsEmpty() throws SQLException {
		when(statement.executeQuery()).thenAnswer(invocation -> noRows());

		assertEquals(1L, db.getHighestTransactionNum());
	}

	@Test
	void executeTransferReturnsMappedTransaction() throws SQLException {
		ResultSet senderBalance = oneRow();
		when(senderBalance.getDouble("Balance")).thenReturn(1000.0);

		ResultSet receiverBalance = oneRow();
		when(receiverBalance.getDouble("Balance")).thenReturn(200.0);

		ResultSet transferred = oneRow();
		stubTransaction(transferred);
		when(statement.executeQuery())
				.thenReturn(senderBalance, receiverBalance, transferred);

		when(statement.executeUpdate()).thenReturn(1);
		when(connection.setSavepoint()).thenReturn(mock(Savepoint.class));

		Transaction result = db.executeTransfer(123L, 456L, 100.0);

		assertNotNull(result);
		assertEquals(9, result.getTransaction_id());
		assertEquals("DEPOSIT", result.getTransaction_type());
		verify(connection).commit();
		verify(connection).setAutoCommit(false);
		verify(connection).setAutoCommit(true);
	}

	@Test
	void executeTransferRollsBackAndReturnsNullWhenUpdateFails() throws SQLException {
		ResultSet senderBalance = oneRow();
		when(senderBalance.getDouble("Balance")).thenReturn(1000.0);

		ResultSet receiverBalance = oneRow();
		when(receiverBalance.getDouble("Balance")).thenReturn(200.0);

		when(statement.executeQuery()).thenReturn(senderBalance, receiverBalance);
		when(connection.setSavepoint()).thenReturn(mock(Savepoint.class));
		when(statement.executeUpdate()).thenThrow(new SQLException("update failed"));

		assertNull(db.executeTransfer(123L, 456L, 100.0));
		verify(connection).rollback(any(Savepoint.class));
		verify(connection, never()).commit();
	}

	@Test
	void executeTransferReturnsNullWhenRollbackAlsoFails() throws SQLException {
		ResultSet senderBalance = oneRow();
		when(senderBalance.getDouble("Balance")).thenReturn(1000.0);

		ResultSet receiverBalance = oneRow();
		when(receiverBalance.getDouble("Balance")).thenReturn(200.0);

		when(statement.executeQuery()).thenReturn(senderBalance, receiverBalance);
		when(connection.setSavepoint()).thenReturn(mock(Savepoint.class));
		when(statement.executeUpdate()).thenThrow(new SQLException("update failed"));
		doThrow(new SQLException("rollback failed"))
				.when(connection).rollback(any(Savepoint.class));

		assertNull(db.executeTransfer(123L, 456L, 100.0));
		verify(connection).rollback(any(Savepoint.class));
	}
}
