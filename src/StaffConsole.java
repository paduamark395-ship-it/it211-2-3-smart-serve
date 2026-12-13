import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * The staff text screen of Smart Serve.
 * Responsibility: let staff (after a PIN) manage orders, the menu and any customer's reservation.
 * It works on the same managers and menu as the customer screen, so the two stay in step.
 */
public class StaffConsole extends BaseConsole {
    /** Demo PIN. A real system would keep hashed staff accounts instead. */
    public static final String DEFAULT_PIN = "1234";
    private static final int MAX_ATTEMPTS = 3;

    private final String pin;

    public StaffConsole(Scanner in, PrintStream out, List<MenuItem> menu,
                        OrderManager orders, TableManager tables, Runnable afterChange) {
        this(in, out, menu, orders, tables, afterChange, DEFAULT_PIN);
    }

    public StaffConsole(Scanner in, PrintStream out, List<MenuItem> menu,
                        OrderManager orders, TableManager tables, Runnable afterChange, String pin) {
        super(in, out, menu, orders, tables, afterChange);
        if (pin == null || pin.isEmpty()) throw new IllegalArgumentException("PIN is required.");
        this.pin = pin;
    }

    /** Asks for the PIN (3 tries). Returns true if staff may enter. */
    public boolean login() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            if (readLine("Staff PIN: ").trim().equals(pin)) return true;
            out.println("Wrong PIN. (" + (MAX_ATTEMPTS - attempt) + " tries left)");
        }
        out.println("Access denied.");
        return false;
    }

    // ---------- main loop ----------

    @Override
    public void run() {
        out.println();
        out.println(BOLD_LINE);
        out.println("            STAFF SCREEN");
        out.println(BOLD_LINE);
        boolean running = true;
        while (running) {
            showOptions();
            running = handleChoice();
        }
        out.println("Leaving the staff screen.");
    }

    private boolean handleChoice() {
        try {
            switch (readInt("Choose: ")) {
                case 1: showAllOrders(); break;
                case 2: updateOrder(); break;
                case 3: showMenu(); break;
                case 4: toggleAvailability(); break;
                case 5: showTables(); break;
                case 6: showAllReservations(); break;
                case 7: cancelAnyReservation(); break;
                case 8: checkOutAnyReservation(); break;
                case 9: showWaitingList(); break;
                case 10: seatNextWaiting(); break;
                case 0: return false;
                default: out.println("Please choose a number from the list.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.println("Error: " + e.getMessage());
        }
        return true;
    }

    private void showOptions() {
        out.println();
        out.println(LINE);
        out.println(" 1. View all orders        5. View tables");
        out.println(" 2. Update an order        6. View all reservations");
        out.println(" 3. View menu              7. Cancel a reservation");
        out.println(" 4. Sold out / available   8. Check a guest out");
        out.println(" 9. View waiting list     10. Seat next waiting party");
        out.println(" 0. Back to start");
        out.println(LINE);
    }

    // ---------- orders ----------

    private void showAllOrders() {
        if (orders.getAll().isEmpty()) {
            out.println("There are no orders yet.");
            return;
        }
        for (Order order : orders.getAll()) {
            out.println();
            out.println("  Customer: " + order.getCustomer().getName() + " [" + order.getCustomer().getTypeLabel()
                    + "] (" + order.getCustomer().getPhone() + ")");
            printOrder(order);
        }
    }

    private void updateOrder() {
        int id = readInt("Order number: ");
        orders.advance(id);
        out.println("Status updated.");
        printOrder(orders.find(id));
        save();
    }

    // ---------- menu ----------

    /** Flips an item between available and sold out. Customers see the change at once. */
    private void toggleAvailability() {
        showMenu();
        MenuItem item = findMenuItem(readInt("Menu item number: "));
        item.setAvailable(!item.isAvailable());
        out.println(item.getName() + " is now " + (item.isAvailable() ? "available." : "sold out."));
        save();
    }

    // ---------- reservations ----------

    private void showAllReservations() {
        LocalDateTime now = LocalDateTime.now();
        if (tables.getReservations().isEmpty()) {
            out.println("There are no reservations.");
            return;
        }
        for (Reservation r : tables.getReservations()) {
            String state = r.isCheckedOut() ? "checked out" : r.isActiveAt(now) ? "seated now"
                    : r.getDateTime().isAfter(now) ? "upcoming" : "finished";
            printReservation(r);
            out.println("      " + r.getCustomer().getName() + " [" + r.getCustomer().getTypeLabel() + "] ("
                    + r.getCustomer().getPhone() + ") - " + state);
        }
    }

    private void showWaitingList() {
        int place = 1;
        if (tables.getWaitingList().size() == 0) {
            out.println("Nobody is waiting.");
            return;
        }
        for (WaitingList.Entry e : tables.getWaitingList().getEntries()) {
            out.println("  " + place++ + ". " + e.getCustomer().getName() + " [" + e.getCustomer().getTypeLabel()
                    + "] party of " + e.getPartySize() + " (" + e.getCustomer().getPhone() + ")");
        }
    }

    private void seatNextWaiting() {
        Reservation r = tables.seatNext(LocalDateTime.now());
        if (r == null) {
            out.println("No waiting party fits a free table right now.");
            return;
        }
        out.println("Seated " + r.getCustomer().getName() + " [" + r.getCustomer().getTypeLabel() + "]:");
        printReservation(r);
        save();
    }

    private void cancelAnyReservation() {
        List<Reservation> upcoming = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Reservation r : tables.getReservations()) {
            if (r.getDateTime().isAfter(now)) upcoming.add(r);
        }
        if (upcoming.isEmpty()) {
            out.println("There are no upcoming reservations.");
            return;
        }
        for (Reservation r : upcoming) printReservation(r);
        int id = readInt("Reservation number to cancel: ");
        if (!containsId(upcoming, id)) {
            throw new IllegalArgumentException("That is not an upcoming reservation.");
        }
        tables.cancel(id);
        out.println("Reservation cancelled.");
        save();
    }

    private void checkOutAnyReservation() {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> seated = new ArrayList<>();
        for (Reservation r : tables.getReservations()) {
            if (r.isActiveAt(now)) seated.add(r);
        }
        if (seated.isEmpty()) {
            out.println("Nobody is seated right now.");
            return;
        }
        for (Reservation r : seated) printReservation(r);
        int id = readInt("Reservation number to check out: ");
        if (!containsId(seated, id)) {
            throw new IllegalArgumentException("That is not a current reservation.");
        }
        tables.checkOut(id, now);
        out.println("Checked out. " + tables.findReservation(id).getTable() + " is available again.");
        save();
    }
}
