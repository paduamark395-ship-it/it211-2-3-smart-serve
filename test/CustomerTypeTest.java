import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Task 3.04 - runs the SAME operations on every customer type and checks the different results.
 * No JUnit needed. Run:  javac *.java && java CustomerTypeTest
 */
public class CustomerTypeTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.0001; }

    private static boolean rejects(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException | IllegalStateException e) { return true; }
    }

    private static List<MenuItem> menu() {
        return Arrays.asList(new MenuItem(1, "Burger", MenuCategory.BURGERS, 100.0));
    }

    /** A table manager that has the max-stay rule, as in the real program. */
    private static TableManager stayTables() {
        TableManager tm = new TableManager(Arrays.asList(new Table(1, 4)));
        tm.addRule(new MaxStayRule());
        return tm;
    }

    private static Order orderOf(Customer c) {
        Order o = new Order(1, c, null);
        o.addItem(menu().get(0), 2);          // subtotal 200
        return o;
    }

    public static void main(String[] args) throws Exception {
        // type -> expected discount, priority, max stay, label
        double[] discount = {0.0, 0.10, 0.15};
        int[] priority = {3, 2, 1};
        int[] maxStay = {120, 180, 240};
        String[] label = {"Regular", "Member", "VIP"};
        CustomerType[] types = CustomerType.values();

        for (int i = 0; i < types.length; i++) {
            Customer c = types[i].create(1, "Ana", "09171234567");   // same call for every type
            String t = label[i] + ": ";
            check(t + "label", c.getTypeLabel().equals(label[i]));
            check(t + "discount rate", near(c.getDiscountRate(), discount[i]));
            check(t + "queue priority", c.getQueuePriority() == priority[i]);
            check(t + "max stay", c.getMaxStayMinutes() == maxStay[i]);
            check(t + "type code", c.getType() == types[i]);

            Order o = orderOf(c);                                      // same operation
            check(t + "order total after discount", near(o.getTotal(), 200.0 * (1 - discount[i])));
            check(t + "subtotal unchanged", near(o.getSubtotal(), 200.0));

            LocalDateTime when = LocalDateTime.now().plusDays(1);
            TableManager tm = stayTables();
            check(t + "stay at its limit accepted",
                    tm.reserve(c, 1, when, 2, maxStay[i]).getDurationMinutes() == maxStay[i]);
            check(t + "stay over its limit rejected",
                    rejects(() -> stayTables().reserve(c, 1, when, 2, c.getMaxStayMinutes() + 30)));
        }

        // Regular cannot book 3 hours; Member and VIP can (same call, different outcome)
        LocalDateTime when = LocalDateTime.now().plusDays(1);
        check("180 min: Regular rejected", rejects(() -> stayTables().reserve(CustomerType.REGULAR.create(1, "A", "1234567"), 1, when, 2, 180)));
        check("180 min: Member accepted", !rejects(() -> stayTables().reserve(CustomerType.MEMBER.create(1, "A", "1234567"), 1, when, 2, 180)));
        check("180 min: VIP accepted", !rejects(() -> stayTables().reserve(CustomerType.VIP.create(1, "A", "1234567"), 1, when, 2, 180)));

        // queue order: sorting by the overridden priority puts VIP first
        List<Customer> queue = new ArrayList<>();
        for (CustomerType t : types) queue.add(t.create(1, "Q" + t, "1234567"));
        queue.sort((a, b) -> Integer.compare(a.getQueuePriority(), b.getQueuePriority()));
        check("queue order is VIP, Member, Regular",
                queue.get(0).getTypeLabel().equals("VIP") && queue.get(1).getTypeLabel().equals("Member")
                        && queue.get(2).getTypeLabel().equals("Regular"));

        // shared validation still lives in the base class
        for (CustomerType t : types) {
            check(t + ": blank name rejected", rejects(() -> t.create(1, " ", "1234567")));
            check(t + ": bad phone rejected", rejects(() -> t.create(1, "Ana", "12ab")));
        }

        // saving and loading keeps each type; old lines (no type column) load as Regular
        Path file = Files.createTempFile("smartserve", ".txt");
        try {
            List<MenuItem> m = menu();
            OrderManager orders = new OrderManager();
            TableManager tables = new TableManager(Arrays.asList(new Table(1, 4)));
            int n = 0;
            for (CustomerType t : types) {
                Cart cart = new Cart();
                cart.add(m.get(0), 1);
                orders.placeOrder(t.create(++n, "P" + t, "0917000000" + n), cart, null);
            }
            DataStore store = new DataStore(file, m);
            store.save(orders, tables);

            OrderManager loaded = new OrderManager();
            store.load(loaded, new TableManager(Arrays.asList(new Table(1, 4))));
            boolean same = loaded.getAll().size() == 3;
            for (int i = 0; same && i < 3; i++) {
                same = loaded.getAll().get(i).getCustomer().getType() == types[i];
            }
            check("save/load keeps each customer type", same);

            Files.write(file, Arrays.asList("ORDER\t1\t1\tOld Ann\t09171234567\t-\t0\t1:2"));
            OrderManager legacy = new OrderManager();
            store.load(legacy, new TableManager(Arrays.asList(new Table(1, 4))));
            check("old save line loads as Regular",
                    legacy.getAll().size() == 1 && legacy.getAll().get(0).getCustomer().getType() == CustomerType.REGULAR);
        } finally {
            Files.deleteIfExists(file);
        }

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
