import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * The customer's text screen of Smart Serve.
 * Responsibility: let a customer browse, order, track and reserve. It has no staff options.
 */
public class CustomerConsole extends BaseConsole {
    /** Accepted input, 24-hour clock: 2026-12-05 18:30 (leading zeros optional). STRICT refuses Feb 30. */
    private static final DateTimeFormatter INPUT_24H = DateTimeFormatter.ofPattern("uuuu-M-d H:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    /** Accepted input, 12-hour clock: 2026-12-05 6:30 PM or 2026-12-05 6 PM (am/pm in any case). */
    private static final DateTimeFormatter INPUT_12H = new DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern("uuuu-M-d h")
            .optionalStart().appendPattern(":mm").optionalEnd()
            .appendPattern(" a")
            .parseDefaulting(ChronoField.MINUTE_OF_HOUR, 0)
            .toFormatter(Locale.US)
            .withResolverStyle(ResolverStyle.STRICT);

    private Cart cart = new Cart();
    private static int nextCustomerId = 1;
    private Customer customer;

    public CustomerConsole(Scanner in, PrintStream out, List<MenuItem> menu,
                           OrderManager orders, TableManager tables, Runnable afterChange) {
        super(in, out, menu, orders, tables, afterChange);
    }

    // ---------- main loop ----------

    @Override
    public void run() {
        out.println();
        out.println(BOLD_LINE);
        out.println("          CUSTOMER SCREEN");
        out.println(BOLD_LINE);
        cart = new Cart();                       // a new visitor starts with an empty cart
        customer = askCustomer();
        out.println("Welcome, " + customer.getName() + "! (" + customer.getTypeLabel() + ", "
                + Math.round(customer.getDiscountRate() * 100) + "% off, stays up to "
                + customer.getMaxStayMinutes() + " min)");
        boolean running = true;
        while (running) {
            showOptions();
            running = handleChoice();
        }
        out.println("Goodbye, " + customer.getName() + "!");
    }

    private boolean handleChoice() {
        try {
            switch (readInt("Choose: ")) {
                case 1: showMenu(); break;
                case 2: addToCart(); break;
                case 3: showCart(); break;
                case 4: placeOrder(); break;
                case 5: trackOrders(); break;
                case 6: showTables(); break;
                case 7: reserveTable(); break;
                case 8: cancelReservation(); break;
                case 9: checkOut(); break;
                case 10: joinWaitingList(); break;
                case 0: return false;
                default: out.println("Please choose a number from the list.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.println("Error: " + e.getMessage());
        }
        return true;
    }

    // ---------- screens ----------

    private void showOptions() {
        out.println();
        out.println(LINE);
        out.println(" 1. View menu          6. View tables");
        out.println(" 2. Add to cart        7. Reserve a table");
        out.println(" 3. View cart          8. Cancel a reservation");
        out.println(" 4. Place order        9. Check out of my table");
        out.println(" 5. Track my orders   10. Join the waiting list");
        out.println(" 0. Back to start");
        out.println(LINE);
    }

    private void showCart() {
        if (cart.isEmpty()) {
            out.println("Your cart is empty.");
            return;
        }
        for (OrderItem line : cart.getItems()) printLine(line);
        out.println(LINE);
        out.println("  Total: " + peso(cart.getTotal()));
        if (customer.getDiscountRate() > 0) {
            out.println("  " + customer.getTypeLabel() + " discount is applied when you place the order.");
        }
    }

    // ---------- actions ----------

    private Customer askCustomer() {
        while (true) {
            try {
                String name = readLine("Your name: ");
                String phone = readLine("Your phone number: ");
                CustomerType type = askType();
                return type.create(nextCustomerId++, name, phone);
            } catch (IllegalArgumentException e) {
                out.println("Error: " + e.getMessage());
            }
        }
    }

    private CustomerType askType() {
        CustomerType[] types = CustomerType.values();
        while (true) {
            out.println("Customer type:");
            for (int i = 0; i < types.length; i++) out.println("  " + (i + 1) + ". " + types[i].getLabel());
            int pick = readInt("Choose type: ");
            if (pick >= 1 && pick <= types.length) return types[pick - 1];
            out.println("Error: choose a number from 1 to " + types.length + ".");
        }
    }

    private void addToCart() {
        int id = readInt("Menu item number: ");
        int quantity = readInt("Quantity: ");
        MenuItem chosen = findMenuItem(id);
        cart.add(chosen, quantity);
        out.println("Added " + quantity + " x " + chosen.getName() + ". Cart total: " + peso(cart.getTotal()));
    }

    private void placeOrder() {
        String text = readLine("Table number (press Enter for pickup): ");
        Integer table = null;
        if (!text.trim().isEmpty()) {
            table = parse(text);
            tables.findTable(table);     // refuses a table that does not exist
        }
        Order order = orders.placeOrder(customer, cart, table);
        out.println();
        out.println("Order placed!");
        printOrder(order);
        save();
    }

    private void trackOrders() {
        List<Order> mine = orders.getOrdersOf(customer);
        if (mine.isEmpty()) {
            out.println("You have no orders yet.");
            return;
        }
        for (Order order : mine) {
            out.println();
            printOrder(order);
        }
    }

    private void reserveTable() {
        int number = readInt("Table number: ");
        int size = readInt("Number of people: ");
        LocalDateTime when = readDateTime();
        int minutes = readDuration();
        Reservation reservation = tables.reserve(customer, number, when, size, minutes);
        out.println("Reservation confirmed!");
        printReservation(reservation);
        save();
    }

    private void joinWaitingList() {
        int size = readInt("Number of people: ");
        tables.getWaitingList().add(customer, size);
        out.println("You are number " + tables.getWaitingList().positionOf(customer) + " on the waiting list.");
    }

    private void cancelReservation() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> upcoming = new ArrayList<>();
        for (Reservation r : tables.getReservationsOf(customer)) {
            if (r.getDateTime().isAfter(now)) upcoming.add(r);
        }
        if (upcoming.isEmpty()) {
            out.println("You have no upcoming reservations.");
            return;
        }
        for (Reservation r : upcoming) printReservation(r);
        int id = readInt("Reservation number to cancel: ");
        if (!containsId(upcoming, id)) {
            throw new IllegalArgumentException("That is not one of your upcoming reservations.");
        }
        tables.cancel(id);
        out.println("Reservation cancelled.");
        save();
    }

    /** The customer leaves before the time they booked; the table becomes available right away. */
    private void checkOut() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> seated = new ArrayList<>();
        for (Reservation r : tables.getReservationsOf(customer)) {
            if (r.isActiveAt(now)) seated.add(r);
        }
        if (seated.isEmpty()) {
            out.println("You are not seated at a table right now.");
            return;
        }
        for (Reservation r : seated) printReservation(r);
        int id = readInt("Reservation number to check out: ");
        if (!containsId(seated, id)) {
            throw new IllegalArgumentException("That is not one of your current reservations.");
        }
        tables.checkOut(id, now);
        out.println("Checked out. Thank you! " + tables.findReservation(id).getTable()
                + " is available again.");
        save();
    }

    // ---------- reading dates ----------

    private LocalDateTime readDateTime() {
        out.println("Examples: 2026-12-05 18:30   or   2026-12-05 6:30 PM   or   2026-12-05 6 PM");
        String text = readLine("Date and time: ").trim();
        text = text.replaceAll("(?i)\\s*(am|pm)$", " $1");      // allow "6:30PM"
        boolean twelveHour = text.toLowerCase().endsWith("am") || text.toLowerCase().endsWith("pm");
        try {
            return LocalDateTime.parse(text, twelveHour ? INPUT_12H : INPUT_24H);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Please type a real date and time, like 2026-12-05 18:30 or 2026-12-05 6:30 PM.");
        }
    }

    /** How long the customer will stay, in minutes. Enter alone means the default. */
    private int readDuration() {
        String text = readLine("How long will you stay, in minutes ("
                + Reservation.MIN_DURATION_MINUTES + " to " + customer.getMaxStayMinutes()
                + ", press Enter for " + Reservation.DEFAULT_DURATION_MINUTES + "): ").trim();
        return text.isEmpty() ? Reservation.DEFAULT_DURATION_MINUTES : parse(text);
    }
}
