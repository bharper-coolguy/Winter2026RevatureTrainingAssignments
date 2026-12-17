package com.banking;

import java.util.Scanner;
import java.sql.SQLException;
import java.util.InputMismatchException;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.utility.TransactionNumberGenerator;


// refactoring info: 
//1. Missing `break` statements in `switch`
//2. Each case falls through to every subsequent case because break is absent.
//3. Selecting any valid menu option will execute multiple operations; for example, selecting 1 will also run options 2 through 9.
//4. Inconsistent exception-handling coverage
//5. SQLException is handled, but database methods may throw unchecked exceptions or other related failures.
//6. Exception handling belongs closer to the operation boundary and may need more precise behavior such as rollback and retry guidance.
//7. Menu validation is stateful and potentially inconsistent
//8. choice retains values across loop iterations.
//9. Invalid input first forces choice = -1, but Integer.parseInt on later iterations can leave stale state if parsing fails.
//10. ArrayLists duplicate database state
//11. customers, accounts, and transactions are maintained even though database integration is intended.
//12. They have unclear synchronization, become stale, and are not used consistently: only the transaction history operation likely retrieves persisted data.
//13. This creates two sources of truth.
//14. Scanner lifetime and resource coupling
//15. scan is created in main and passed to many operations.
//16. main owns interactive I/O, while BankOperations also appears likely to perform I/O, reducing separation between UI and business logic.
//17. Wildcard import
//18. import com.banking.model.* can obscure which types are actually required and creates namespace ambiguity.
//19. Explicit imports improve compile-time clarity and maintainability.
//20. Dead or misleading comments
//21. Comments discuss a TODO, obsolete collections, and uncertainty about exception placement.
//22. They state implementation intentions but do not document active behavior or invariant rules.
//23. Missing return/exit behavior in menu case `9`
//24. Since choice == 9 already controls the loop, the case 9 block is effectively no-op.
//25. It is misleading and could invite incorrect behavior after the switch is eventually fixed.
//26. Hard-coded menu values
//27. Menu numbers and switch branches are duplicated in the loop.
//28. A change to one requires coordinated changes elsewhere.
//29. Unbounded, generic collection types
//30. ArrayList<Transaction>[] and related collections have no domain or transaction-boundary guarantees.
//31. The implementation has no clear reason to expose in-memory lists in main.
//32. Potential null or malformed transfer result
//33. ops.transferMoney(scan) is assumed to return exactly two non-null Transaction objects.
//34. Missing validation at the call site makes failures difficult to diagnose.
//35. Minimal rollback or transaction semantics
//36. A transfer should be atomic, with verification, debit, credit, and transaction recording completed as one database transaction.
//37. Handling only SQL exceptions in main does not ensure database consistency.
//38. Mixed responsibilities
//39. main initializes dependencies, owns UI, constructs collections, parses input, dispatches operations, and handles domain/database exceptions.
//40. This makes the entry point harder to test and reduces cohesion.
//41. Potential database resource lifecycle issue
//42. DBConnection is created once and never explicitly closed.
//43. Database connections and transactional resources may leak until garbage collection or process exit.
//44. Comments reveal architecture uncertainty
//45. Statements such as “Not sure multi-threading is relevant” and “Not ultimately sure” indicate unresolved design decisions.
//46. The resulting design lacks a clear, documented concurrency and exception-policy rationale.
//47. Low-value catch in menu parsing
//48. Invalid numeric input is caught and then silently handled through shared range validation.
//49. This can obscure the distinction between malformed text and numeric out-of-range values.

public class Main {

	public static void main(String[] args) {
		System.out.println("====================================\r\n"
				+ "       BANKING MANAGEMENT SYSTEM\r\n"
				+ "====================================\r\n");
		DBConnection dbc = new DBConnection();
		BankOperations ops = new BankOperations(dbc);
		try {
			TransactionNumberGenerator.initializeTransferReference(dbc);
		} catch (SQLException e) {
			System.out.println("Unable to initialize transaction reference number!");
		}
		
		Scanner scan = new Scanner(System.in);
		
		int choice = -1;
		while (choice != 9) {
			System.out.println("1. Create Customer");
			System.out.println("2. Create Bank Account");
			System.out.println("3. View Customer Details");
			System.out.println("4. Deposit Money");
			System.out.println("5. Withdraw Money");
			System.out.println("6. Check Account Balance");
			System.out.println("7. Transfer Money");
			System.out.println("8. View Transaction History");
			System.out.println("9. Exit\n"); //Extra newline for spacing
			
			System.out.println("Enter your choice: ");
			try {
				choice = scan.nextInt();
				scan.nextLine();
			} catch (InputMismatchException e) {
				System.out.println("Please enter a number from 1-9!\n");
				continue;
			}
			
			// If input was invalid, restart from choice selection.
			if (choice < 1 || choice > 9) {
				System.out.println("Please enter a number from 1-9.\n");
				choice = -1;
				continue;
			}
			try {
				switch (choice) {
					case 1:
						ops.createCustomer(scan);
						break;
					case 2:
						ops.createBankAccount(scan);
						break;
					case 3:
						ops.viewCustomerDetails(scan);
						break;
					case 4:
						ops.depositMoney(scan);
						break;
					case 5:
						ops.withdrawMoney(scan);
						break;
					case 6:
						ops.checkBalance(scan);
						break;
					case 7:
						// A transfer creates 2 transactions
						ops.transferMoney(scan);
						break;
					case 8:
						ops.viewHistory(scan);
						break;
					case 9:
						break;
				}
			} // Note that the output in both cases should be provided
			  // by the exception constructors
			catch (InsufficientBalanceException e) {
				// Not ultimately sure that I want to handle these exceptions
				// in main, but for now I'll do this to kick people back to option select
				System.out.println(e.getMessage());
			} catch (InvalidAccountException e) {
				System.out.println(e.getMessage());
			} catch (SQLException e) {
				System.out.println("Something went wrong with the database!"
						+ "\nYour request may not have processed.");
				e.printStackTrace();
			}
			
			System.out.println("Press enter to return to main menu.");
			// Wait for user to press enter so they have
			// a chance to look over the information they received.
			String wait = scan.nextLine();
		}
		
		System.out.println("Thank you for banking with us!");
		scan.close();
	}
}
