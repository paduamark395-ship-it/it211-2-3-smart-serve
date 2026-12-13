import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Task 6.02 - save and load from a CSV file, including a missing and a damaged file. */
public class DataStoreTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static List<MenuItem> menu() {
        return Arrays.asList(new MenuItem(1, "Burger", MenuCategory.BURGERS, 100), new MenuItem(2, "Cola", MenuCategory.DRINKS, 40));
    }

    private static TableManager tables() { return new TableManager(Arrays.asList(new Table(1, 2), new Table(2, 4))); }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("ss-test");
        Path file = dir.resolve("data.csv");
        try {
            // missing file: first run, nothing happens
            DataStore store = new DataStore(file, menu());
            check("missing file loads as empty, no error", store.load(new OrderManager(), tables()) == 0);

            // save one run
            OrderManager orders = new OrderManager();
            TableManager tm = tables();
            Cart cart = new Cart();
            cart.add(menu().get(0), 2);
            cart.add(menu().get(1), 3);
            Customer vip = CustomerType.VIP.create(1, "Cruz, \"Ana\" Maria", "09171234567");
            orders.placeOrder(vip, cart, 2);
            orders.advance(1);
            tm.reserve(vip, 2, LocalDate.now().plusDays(2).atTime(12, 0), 3, 150);
            store.save(orders, tm);

            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            check("file is comma separated", lines.get(0).startsWith("ORDER,1,") && !lines.get(0).contains("\t"));
            check("name with comma and quotes is quoted", lines.get(0).contains("\"Cruz, \"\"Ana\"\" Maria\""));

            // next run
            OrderManager o2 = new OrderManager();
            TableManager t2 = tables();
            int skipped = new DataStore(file, menu()).load(o2, t2);
            check("nothing skipped", skipped == 0);
            Order o = o2.find(1);
            check("name survives commas and quotes", o.getCustomer().getName().equals("Cruz, \"Ana\" Maria"));
            check("customer type survives", o.getCustomer().getType() == CustomerType.VIP);
            check("items survive", o.getItems().size() == 2 && o.getItems().get(1).getQuantity() == 3);
            check("total survives (VIP discount)", Math.abs(o.getTotal() - (200 + 120) * 0.85) < 0.001);
            check("status survives", o.getStatus() == OrderStatus.PREPARING);
            check("table survives", o.getTableNumber() == 2);
            check("reservation survives", t2.getReservations().size() == 1
                    && t2.getReservations().get(0).getDurationMinutes() == 150
                    && t2.getReservations().get(0).getPartySize() == 3);

            // new ids continue after loaded ones
            Cart c2 = new Cart();
            c2.add(menu().get(0), 1);
            check("new order id continues", o2.placeOrder(vip, c2, null).getId() == 2);

            // damaged file: bad lines skipped, good lines kept, backup made, clear count returned
            Files.write(file, Arrays.asList(
                    lines.get(0), "this is not a record", "ORDER,x,y", "ORDER,5,1,\"Unclosed,0917,-,0,1:1"),
                    StandardCharsets.UTF_8);
            OrderManager o3 = new OrderManager();
            int bad = new DataStore(file, menu()).load(o3, tables());
            check("damaged lines are counted", bad == 3);
            check("good line still loads", o3.getAll().size() == 1);
            check("backup copy kept", Files.exists(dir.resolve("data.csv.bak")));

            // file that cannot be read as text at all
            Files.write(file, new byte[]{(byte) 0xff, (byte) 0xfe, (byte) 0xc3, 0x28, 0x0a});
            String message = "";
            try { new DataStore(file, menu()).load(new OrderManager(), tables()); }
            catch (IllegalStateException e) { message = e.getMessage(); }
            check("unreadable file gives a clear message", message.startsWith("Could not read saved data"));

            // old tab-separated file still loads
            Files.write(file, Arrays.asList("ORDER\t1\t1\tOld Ann\t09171234567\t-\t0\t1:2,2:1"), StandardCharsets.UTF_8);
            OrderManager o4 = new OrderManager();
            new DataStore(file, menu()).load(o4, tables());
            check("old tab file loads as Regular", o4.getAll().size() == 1
                    && o4.find(1).getItems().size() == 2 && o4.find(1).getCustomer().getType() == CustomerType.REGULAR);
        } finally {
            for (Path p : new Path[]{file, dir.resolve("data.csv.bak"), dir.resolve("data.csv.tmp"), dir}) Files.deleteIfExists(p);
        }
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
