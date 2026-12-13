import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Task 5.04 - one whole day through the real screens with typed input:
 * a VIP and a Regular customer order and book, join the waiting list, staff handle everything,
 * then the data is saved and loaded again. Run: javac *.java && java FullFlowTest
 */
public class FullFlowTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static String run(String input, List<MenuItem> menu, OrderManager orders, TableManager tables,
                              Runnable save, boolean staff) {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buf);
        Scanner in = new Scanner(input);
        if (staff) new StaffConsole(in, out, menu, orders, tables, save).run();
        else new CustomerConsole(in, out, menu, orders, tables, save).run();
        return buf.toString();
    }

    public static void main(String[] args) throws Exception {
        List<MenuItem> menu = new ArrayList<>();
        menu.add(new MenuItem(1, "Classic Burger", MenuCategory.BURGERS, 120));
        menu.add(new MenuItem(2, "Cola", MenuCategory.DRINKS, 45));
        TableManager tables = new TableManager(Arrays.asList(new Table(1, 2), new Table(2, 4)));
        // Same rules as the real program except opening hours: "seat the waiting party now" must pass
        // whatever time of day the test runs (a 90 minute stay right now can pass 22:00 closing).
        tables.addRule(new MaxStayRule());
        tables.addRule(new AdvanceBookingRule(30));
        tables.addRule(new MaxUpcomingRule(3));
        OrderManager orders = new OrderManager();
        Path file = Files.createTempFile("smartserve-flow", ".txt");
        DataStore store = new DataStore(file, menu);
        Runnable save = () -> store.save(orders, tables);
        String day = LocalDate.now().plusDays(2).toString();

        try {
            // VIP: order 2 burgers (240), reserve table 2 for 200 min
            String vipOut = run("Vera\n09171111111\n3\n2\n1\n2\n4\n\n"
                    + "7\n2\n3\n" + day + " 12:00\n200\n0\n", menu, orders, tables, save, false);
            check("VIP welcome shows 15% off", vipOut.contains("VIP, 15% off"));
            check("VIP receipt shows subtotal 240", vipOut.contains("Subtotal: P240.00"));
            check("VIP receipt shows total 204", vipOut.contains("Total: P204.00"));
            check("VIP reservation confirmed for 200 min", vipOut.contains("Reservation confirmed"));

            // Regular: same order, no discount; 200 min stay refused with a clear message
            String regOut = run("Rico\n09172222222\n1\n2\n1\n2\n4\n\n"
                    + "7\n2\n3\n" + day + " 15:00\n200\n10\n2\n0\n", menu, orders, tables, save, false);
            check("Regular pays full 240", regOut.contains("Total: P240.00") && !regOut.contains("discount: -"));
            check("Regular 200 min stay refused", regOut.contains("Regular customers can stay up to 120 minutes."));
            check("Regular joins waiting list", regOut.contains("You are number 1 on the waiting list."));

            // Staff: view orders, move order 1 forward, view reservations and waiting list
            String staffOut = run("1\n2\n1\n6\n9\n0\n", menu, orders, tables, save, true);
            check("staff sees customer types", staffOut.contains("[VIP]") && staffOut.contains("[Regular]"));
            check("staff moved order 1 on", orders.find(1).getStatus() == OrderStatus.PREPARING);
            check("staff sees the waiting list", staffOut.contains("Rico [Regular] party of 2"));

            // Staff seats the waiting party (a table is free right now)
            String seatOut = run("10\n0\n", menu, orders, tables, save, true);
            check("staff seats the waiting customer", seatOut.contains("Seated Rico [Regular]"));
            check("waiting list is empty afterwards", tables.getWaitingList().size() == 0);

            // Bad input never crashes a screen
            String junk = run("Zed\n09173333333\n9\n2\nabc\n99\n0\n", menu, orders, tables, save, false);
            check("bad type then bad menu input handled", junk.contains("Error:") && junk.contains("Goodbye"));

            // Save and load keeps customers, discounts and reservations
            OrderManager o2 = new OrderManager();
            TableManager t2 = new TableManager(Arrays.asList(new Table(1, 2), new Table(2, 4)));
            store.load(o2, t2);
            check("orders reloaded", o2.getAll().size() == 2);
            check("VIP order reloaded with discount", o2.find(1).getCustomer().getType() == CustomerType.VIP
                    && Math.abs(o2.find(1).getTotal() - 204.0) < 0.001);
            check("order status reloaded", o2.find(1).getStatus() == OrderStatus.PREPARING);
            check("reservations reloaded", t2.getReservations().size() == 2);
            check("VIP 200 min stay reloaded", t2.getReservations().get(0).getDurationMinutes() == 200);
        } finally {
            Files.deleteIfExists(file);
        }

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
