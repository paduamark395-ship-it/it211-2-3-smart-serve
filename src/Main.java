import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Starts Smart Serve. It sets things up, loads saved data, then lets the user pick the
 * customer screen or the staff screen. Both screens share the same data, so they stay connected.
 */
public class Main {
    private static final Path DATA_FILE = Paths.get("smart-serve-data.csv");

    public static void main(String[] args) {
        List<MenuItem> menu = new ArrayList<>();
        menu.add(new MenuItem(1, "Classic Burger", MenuCategory.BURGERS, 120));
        menu.add(new MenuItem(2, "Cheese Burger", MenuCategory.BURGERS, 140));
        menu.add(new MenuItem(3, "Crispy Chicken", MenuCategory.CHICKEN, 150));
        menu.add(new MenuItem(4, "Chicken Tenders", MenuCategory.CHICKEN, 130));
        menu.add(new MenuItem(5, "Fries", MenuCategory.SIDES, 60));
        menu.add(new MenuItem(6, "Onion Rings", MenuCategory.SIDES, 70));
        menu.add(new MenuItem(7, "Iced Tea", MenuCategory.DRINKS, 50));
        menu.add(new MenuItem(8, "Cola", MenuCategory.DRINKS, 45));

        TableManager tables = new TableManager(Arrays.asList(
                new Table(1, 2), new Table(2, 2), new Table(3, 2),
                new Table(4, 4), new Table(5, 4), new Table(6, 4)));
        for (BookingRule rule : BookingRules.standard()) tables.addRule(rule);
        OrderManager orders = new OrderManager();

        DataStore store = new DataStore(DATA_FILE, menu);
        int skipped = 0;
        try {
            skipped = store.load(orders, tables);
        } catch (IllegalStateException e) {
            System.out.println("Warning: " + e.getMessage() + " Starting with no saved data.");
        }
        if (!orders.getAll().isEmpty() || !tables.getReservations().isEmpty()) {
            System.out.println("Loaded " + orders.getAll().size() + " order(s) and "
                    + tables.getReservations().size() + " reservation(s) from " + DATA_FILE + ".");
        }
        if (skipped > 0) {
            System.out.println("Warning: " + skipped + " saved line(s) could not be read and were skipped."
                    + " A copy of the original file was kept as " + DATA_FILE + ".bak.");
        }

        // One Scanner and one set of managers, shared by both screens.
        Scanner scanner = new Scanner(System.in);
        Runnable save = () -> store.save(orders, tables);
        CustomerConsole customerScreen = new CustomerConsole(scanner, System.out, menu, orders, tables, save);
        StaffConsole staffScreen = new StaffConsole(scanner, System.out, menu, orders, tables, save);

        showWelcome();
        try {
            boolean running = true;
            while (running) {
                switch (askRole(scanner)) {
                    case 1: customerScreen.run(); break;
                    case 2: if (staffScreen.login()) staffScreen.run(); break;
                    case 0: running = false; break;
                    default: System.out.println("Please choose 1, 2 or 0.");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            System.out.println("Input ended.");
        }
        System.out.println("Thank you for using Smart Serve!");
    }

    private static void showWelcome() {
        System.out.println("========================================");
        System.out.println("            SMART SERVE");
        System.out.println("   Order, track and reserve with ease");
        System.out.println("========================================");
    }

    /** Returns 1 (customer), 2 (staff), 0 (exit), or -1 for anything that is not a number. */
    private static int askRole(Scanner scanner) {
        System.out.println();
        System.out.println(" Who is using Smart Serve?");
        System.out.println("  1. Customer");
        System.out.println("  2. Staff");
        System.out.println("  0. Exit");
        System.out.print("Choose: ");
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
