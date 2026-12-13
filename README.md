# Smart Serve

A Java console app for restaurant ordering and table reservations (IT211, section 2-3).
Customers (Regular, Member, VIP) order food and book tables. Staff manage orders, reservations and the waiting list.

## How to run
You need a JDK (Java 8 or newer). In the project folder:

**Windows PowerShell**
```
javac (Get-ChildItem *.java).Name
java Main
```
**Mac / Linux / Git Bash**
```
javac *.java
java Main
```
Choose 1 for customer or 2 for staff (PIN `1234`). Data is saved to `smart-serve-data.csv` (opens in Excel).

Tests (plain Java, no JUnit): `java CustomerTypeTest`, `java RulesAndQueueTest`, `java DataStoreTest`, `java FullFlowTest`.

## Team and classes
| Member | Role | Classes they wrote |
|---|---|---|
| Janna Adelhene Meji... | Lead Developer | _fill in_ |
| Aizie Botalon | Backend Developer | _fill in_ |
| Charly B. Datur | QA / Frontend | _fill in_ |
| Amy Gerero | Frontend / QA | _fill in_ |
| Hazel Ann S. Gunao | Documentation | _fill in_ |
| Mark Padua | Project Manager | _fill in_ |

## Design in one paragraph
`Customer` is abstract; `RegularCustomer`, `MemberCustomer` and `VipCustomer` override discount, queue priority and longest stay, so no code checks the customer type. Booking limits are `BookingRule` objects that `TableManager` runs without knowing what they check, so a new rule is one new class plus one line in `BookingRules`. The consoles only read input and print; managers hold the logic; `DataStore` saves to CSV.

## Files
- `Customer`, `RegularCustomer`, `MemberCustomer`, `VipCustomer`, `CustomerType` - the customer hierarchy
- `MenuItem`, `MenuCategory`, `Cart`, `OrderItem`, `Order`, `OrderStatus`, `OrderManager` - ordering
- `Table`, `Reservation`, `TableManager`, `WaitingList` - tables and queue
- `BookingRule`, `BookingRequest`, `BookingRuleException`, `MaxStayRule`, `AdvanceBookingRule`, `OpeningHoursRule`, `MaxUpcomingRule`, `BookingRules` - rules
- `BaseConsole`, `CustomerConsole`, `StaffConsole`, `Main` - screens and start-up
- `DataStore` - CSV save and load
- `diagrams/` - class (3), use-case and sequence diagrams as PNG (+ editable `.mmd`)
- `docs/` - demo script and study guide

## Known limits
The waiting list is not saved. Saved reservations are not re-checked against rules when loaded. Swing GUI (optional 6.07/6.08) was not built.
