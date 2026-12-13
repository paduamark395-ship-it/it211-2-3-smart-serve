# Smart Serve

A Java console app for restaurant ordering and table reservations (IT211, section 2-3).
Customers (Regular, Member, VIP) order food and book tables. Staff manage orders, reservations and the waiting list.

## How to run
You need a JDK (Java 8 or newer). Check with `javac -version`.

**Option 1 - VS Code (easiest)**
1. Install the "Extension Pack for Java" (Extensions tab).
2. File > Open Folder and choose the `SmartServe` folder.
3. Open `Main.java` and click **Run** above `public static void main` (or the play button at the top right).
4. The program runs in the terminal panel at the bottom. Click inside it and type your choices.

**Option 2 - double-click on Windows**
Double-click `run.bat` (compiles, then runs in its own console window).

**Option 3 - terminal (PowerShell, in the project folder)**
```
javac (Get-ChildItem *.java).Name
java Main
```
On Mac / Linux / Git Bash use `javac *.java` then `java Main`.

In the program choose 1 for customer or 2 for staff (PIN `1234`). Data is saved to `smart-serve-data.csv` (opens in Excel).

## How to run the tests
The tests are in the `tests/` folder (plain Java, no JUnit). Double-click `tests\run-tests.bat`, or in a terminal from the project folder:
```
javac -sourcepath . -d out tests/CustomerTypeTest.java tests/RulesAndQueueTest.java tests/DataStoreTest.java tests/FullFlowTest.java
java -cp out CustomerTypeTest
java -cp out RulesAndQueueTest
java -cp out DataStoreTest
java -cp out FullFlowTest
```
Each prints PASS or FAIL for every check and ends with "0 failed" when all is well. Run the tests from the terminal or the bat file, not the VS Code Run button, because they need the program files compiled with them.

## Team and classes
| Member | Role | Classes they wrote |
|---|---|---|
| Janna Adelhene Meji... | Lead Developer | `Customer`, `RegularCustomer`, `MemberCustomer`, `VipCustomer`, `CustomerType`, `BookingRule`, `BookingRules` |
| Aizie Botalon | Backend Developer | `Order`, `OrderItem`, `Cart`, `OrderManager`, `OrderStatus`, `MenuItem`, `DataStore` |
| Charly B. Datur | QA / Frontend lead | `BaseConsole`, `CustomerConsole`, `RulesAndQueueTest`, `DataStoreTest` |
| Amy Gerero | Frontend / QA | `StaffConsole`, `MenuCategory`, `CustomerTypeTest`, `FullFlowTest` |
| Hazel Ann S. Gunao | Documentation | `BookingRequest`, `BookingRuleException`, `MaxStayRule`, `AdvanceBookingRule`, `OpeningHoursRule`, `MaxUpcomingRule` (also diagrams and this README) |
| Mark Padua | Project Manager | `Main`, `Table`, `Reservation`, `TableManager`, `WaitingList` (also demo script and submission) |

## Design in one paragraph
`Customer` is abstract; `RegularCustomer`, `MemberCustomer` and `VipCustomer` override discount, queue priority and longest stay, so no code checks the customer type. Booking limits are `BookingRule` objects that `TableManager` runs without knowing what they check, so a new rule is one new class plus one line in `BookingRules`. The consoles only read input and print; managers hold the logic; `DataStore` saves to CSV.

## Files
- `Customer`, `RegularCustomer`, `MemberCustomer`, `VipCustomer`, `CustomerType` - the customer hierarchy
- `MenuItem`, `MenuCategory`, `Cart`, `OrderItem`, `Order`, `OrderStatus`, `OrderManager` - ordering
- `Table`, `Reservation`, `TableManager`, `WaitingList` - tables and queue
- `BookingRule`, `BookingRequest`, `BookingRuleException`, `MaxStayRule`, `AdvanceBookingRule`, `OpeningHoursRule`, `MaxUpcomingRule`, `BookingRules` - rules
- `BaseConsole`, `CustomerConsole`, `StaffConsole`, `Main` - screens and start-up
- `DataStore` - CSV save and load
- `tests/` - the four test classes and `run-tests.bat`
- `diagrams/` - class (3), use-case and sequence diagrams as PNG (+ editable `.mmd`)
- `docs/` - demo script and study guide

## Known limits
The waiting list is not saved. Saved reservations are not re-checked against rules when loaded. Swing GUI (optional 6.07/6.08) was not built.
