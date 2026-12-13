# Smart Serve - Class Assignment

33 Java files (29 program types + 4 test classes) split across 6 members. Edit a name or file if it does not match who actually wrote it.

| Member | Role | Files | Count |
|---|---|---|---|
| Janna Adelhene Meji... | Lead Developer | `Customer`, `RegularCustomer`, `MemberCustomer`, `VipCustomer`, `CustomerType`, `BookingRule`, `BookingRules` | 7 |
| Aizie Botalon | Backend Developer | `Order`, `OrderItem`, `Cart`, `OrderManager`, `OrderStatus`, `MenuItem`, `DataStore` | 7 |
| Mark Padua | Project Manager | `Main`, `Table`, `Reservation`, `TableManager`, `WaitingList` | 5 |
| Hazel Ann S. Gunao | Documentation | `BookingRequest`, `BookingRuleException`, `MaxStayRule`, `AdvanceBookingRule`, `OpeningHoursRule`, `MaxUpcomingRule` | 6 |
| Charly B. Datur | QA / Frontend lead | `BaseConsole`, `CustomerConsole`, `RulesAndQueueTest`, `DataStoreTest` | 4 |
| Amy Gerero | Frontend / QA | `StaffConsole`, `MenuCategory`, `CustomerTypeTest`, `FullFlowTest` | 4 |

Also: Hazel owns the diagrams and README; Mark owns the demo script and final submission.

## What each member explains

**Janna - customer hierarchy and rule interface**
- `Customer` is abstract: shared id, name, phone and validation; discount, queue priority and max stay are abstract.
- Three subclasses override those methods (0/10/15% discount; priority 3/2/1; stay 120/180/240 min).
- `CustomerType` builds the right subclass, so there are no type checks. `BookingRule` is the interface every rule implements.

**Aizie - ordering and saving**
- `Order` keeps its lines private and returns copies; status moves Received, Preparing, Ready, Completed in order.
- `Order.getTotal()` calls `customer.getDiscountRate()` (polymorphism).
- `OrderManager` turns a cart into an order. `DataStore` saves and loads CSV, keeps a `.bak` copy, and skips damaged lines.

**Mark - tables and start-up**
- `Reservation` validates its own data (future time, seats, 30-240 min). `Table` holds number and seats.
- `TableManager` stops double booking, runs every `BookingRule`, finds the smallest free table, and seats the next waiting party.
- `WaitingList` orders by customer queue priority, then arrival. `Main` wires everything together.

**Hazel - rules**
- `BookingRequest` is what a rule reads; `BookingRuleException` carries the rule name and a message safe to show.
- Four rules: max stay, advance booking (30 days), opening hours (10:00-22:00), upcoming limit (3).
- A new rule is one new class plus one line in `BookingRules`; no existing class is edited.

**Charly - customer screen and rule tests**
- `BaseConsole` holds shared printing and input; consoles only read, print and call managers.
- `CustomerConsole` runs the customer menu and catches exceptions.
- `RulesAndQueueTest` tests each rule, a rule added without editing code, capacity and the queue. `DataStoreTest` tests CSV save/load and damaged files.

**Amy - staff screen and full-flow tests**
- `StaffConsole`: PIN login, orders, reservations, waiting list, seat next.
- `MenuCategory` groups menu items.
- `CustomerTypeTest` runs the same operations on every customer type. `FullFlowTest` runs a whole day through both screens, then saves and reloads.

## Four pillars, by member
- Encapsulation: Aizie (`Order`), Mark (`Reservation`)
- Abstraction: Janna (`Customer`, `BookingRule`), Charly (`BaseConsole`)
- Inheritance: Janna (customer types), Charly and Amy (consoles), Hazel (rules)
- Polymorphism: Janna (`getDiscountRate`), Aizie (`getTotal`), Mark (`seatNext`, rule loop)
