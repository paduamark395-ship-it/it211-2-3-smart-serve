import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Shared parts of the customer and staff screens.
 * Responsibility: reading input and printing things both consoles need.
 * It holds no business rules; the model classes do the checking.
 *
 * Both consoles are built with the SAME menu, managers and save callback, so a change made on
 * one screen (for example staff moving an order forward) is seen at once on the other.
 */
public abstract class BaseConsole {
    /** How dates are shown on screen. */
    protected static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    protected static final DateTimeFormatter TIME_ONLY = DateTimeFormatter.ofPattern("HH:mm");
    protected static final String BOLD_LINE = "========================================";
    protected static final String LINE = "----------------------------------------";

    protected final Scanner in;
    protected final PrintStream out;
    protected final List<MenuItem> menu;
    protected final OrderManager orders;
    protected final TableManager tables;
    private final Runnable afterChange;

    /**
     * @param in          one Scanner shared by every console (two Scanners on System.in would lose input)
     * @param afterChange runs after every order, reservation or menu change (used to save the data)
     */
    protected BaseConsole(Scanner in, PrintStream out, List<MenuItem> menu,
                          OrderManager orders, TableManager tables, Runnable afterChange) {
        if (in == null || out == null) throw new IllegalArgumentException("Input and output are required.");
        if (menu == null || orders == null || tables == null) {
            throw new IllegalArgumentException("Menu, orders and tables are required.");
        }
        this.in = in;
        this.out = out;
        this.menu = menu;
        this.orders = orders;
        this.tables = tables;
        this.afterChange = afterChange == null ? () -> { } : afterChange;
    }

    /** Runs this console until the user chooses to go back (0). Returns to the role screen. */
    public abstract void run();

    // ---------- screens both consoles use ----------

    protected void showMenu() {
        for (MenuCategory category : MenuCategory.values()) {
            boolean headerShown = false;
            for (MenuItem item : menu) {
                if (item.getCategory() != category) continue;
                if (!headerShown) {
                    out.println();
                    out.println(" " + category.getLabel().toUpperCase());
                    headerShown = true;
                }
                out.println(String.format("  %2d. %-18s %9s%s", item.getId(), item.getName(),
                        peso(item.getPrice()), item.isAvailable() ? "" : "  (sold out)"));
            }
        }
    }

    protected void showTables() {
        LocalDateTime now = LocalDateTime.now();
        out.println();
        out.println(" TABLES");
        for (Table t : tables.getTables()) {
            String status = "Available now";
            if (tables.activeReservation(t.getNumber(), now) != null) {
                status = "Reserved now - free again at "
                        + tables.freeAgainAt(t.getNumber(), now).format(FORMAT);
            }
            out.println("  " + t + " - " + status);
            for (Reservation r : tables.getReservations()) {
                if (r.getTable().getNumber() == t.getNumber() && r.getDateTime().isAfter(now)) {
                    out.println("      Reserved: " + r.getDateTime().format(FORMAT)
                            + " until " + endLabel(r) + " (" + r.getPartySize() + " people)");
                }
            }
        }
    }

    // ---------- helpers ----------

    protected boolean containsId(List<Reservation> list, int id) {
        for (Reservation r : list) {
            if (r.getId() == id) return true;
        }
        return false;
    }

    protected MenuItem findMenuItem(int id) {
        for (MenuItem item : menu) {
            if (item.getId() == id) return item;
        }
        throw new IllegalArgumentException("No menu item with number " + id + ".");
    }

    /** Saves after a change. The change already happened, so a failed save is only a warning. */
    protected void save() {
        try {
            afterChange.run();
        } catch (IllegalStateException e) {
            out.println("Warning: " + e.getMessage());
        }
    }

    // ---------- printing helpers ----------

    protected void printOrder(Order order) {
        String where = order.getTableNumber() == null ? "Pickup" : "Table " + order.getTableNumber();
        out.println("  Order #" + order.getId() + " | " + where);
        for (OrderItem line : order.getItems()) printLine(line);
        out.println(LINE);
        if (order.getDiscount() > 0) {
            out.println("  Subtotal: " + peso(order.getSubtotal()));
            out.println("  " + order.getCustomer().getTypeLabel() + " discount: -" + peso(order.getDiscount()));
        }
        out.println("  Total: " + peso(order.getTotal()));
        out.println("  Status: " + order.getStatus().getLabel());
        out.println("  " + progress(order));
    }

    protected void printLine(OrderItem line) {
        out.println(String.format("  %-26s %9s",
                line.getQuantity() + " x " + line.getItem().getName(), peso(line.getSubtotal())));
    }

    protected void printReservation(Reservation r) {
        out.println("  #" + r.getId() + "  " + r.getTable() + "  for " + r.getPartySize()
                + "  on " + r.getDateTime().format(FORMAT) + " until " + endLabel(r)
                + " (" + r.getDurationMinutes() + " min)");
    }

    /** Shows only the time when the stay ends on the same day, otherwise the full date. */
    protected String endLabel(Reservation r) {
        LocalDateTime end = r.getEndTime();
        return end.toLocalDate().equals(r.getDateTime().toLocalDate())
                ? end.format(TIME_ONLY) : end.format(FORMAT);
    }

    /** Example: [X] Received  [X] Preparing  [ ] Ready  [ ] Completed */
    protected String progress(Order order) {
        StringBuilder bar = new StringBuilder();
        for (OrderStatus step : OrderStatus.values()) {
            String name = step.name().charAt(0) + step.name().substring(1).toLowerCase();
            bar.append(step.ordinal() <= order.getStatus().ordinal() ? "[X] " : "[ ] ").append(name).append("  ");
        }
        return bar.toString().trim();
    }

    protected String peso(double amount) {
        return String.format(Locale.US, "P%.2f", amount);
    }

    // ---------- reading input ----------

    protected String readLine(String prompt) {
        out.print(prompt);
        return in.nextLine();
    }

    protected int readInt(String prompt) {
        return parse(readLine(prompt));
    }

    protected int parse(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please type a whole number.");
        }
    }
}
