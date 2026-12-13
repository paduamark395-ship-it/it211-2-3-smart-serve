import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

/** Tasks 4.02 to 4.04: rule variants, capacity and queue logic, adding a rule without editing code. */
public class RulesAndQueueTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static boolean refusedBy(String rule, Runnable r) {
        try { r.run(); return false; }
        catch (BookingRuleException e) { return e.getRuleName().equals(rule); }
        catch (RuntimeException e) { return false; }
    }

    private static boolean accepts(Runnable r) {
        try { r.run(); return true; } catch (RuntimeException e) { return false; }
    }

    private static TableManager manager() {
        TableManager tm = new TableManager(Arrays.asList(new Table(1, 2), new Table(2, 4), new Table(3, 4)));
        for (BookingRule rule : BookingRules.standard()) tm.addRule(rule);
        return tm;
    }

    private static Customer cust(CustomerType t, int n) { return t.create(n, "C" + n, "0917000000" + n); }

    private static LocalDateTime at(int daysAhead, int hour) {
        return LocalDate.now().plusDays(daysAhead).atTime(hour, 0);
    }

    public static void main(String[] args) {
        Customer regular = cust(CustomerType.REGULAR, 1);
        Customer vip = cust(CustomerType.VIP, 2);

        // 4.02 rule variants
        check("opening hours: too early refused", refusedBy("Opening hours", () -> manager().reserve(regular, 2, at(2, 8), 2, 60)));
        check("opening hours: runs past closing refused", refusedBy("Opening hours", () -> manager().reserve(regular, 2, at(2, 21), 2, 90)));
        check("opening hours: inside hours accepted", accepts(() -> manager().reserve(regular, 2, at(2, 12), 2, 90)));
        check("advance booking: 60 days ahead refused", refusedBy("Advance booking", () -> manager().reserve(regular, 2, at(60, 12), 2, 60)));
        check("max stay: Regular 150 refused", refusedBy("Max stay", () -> manager().reserve(regular, 2, at(2, 12), 2, 150)));
        check("max stay: VIP 150 accepted", accepts(() -> manager().reserve(vip, 2, at(2, 12), 2, 150)));
        TableManager tm = manager();
        tm.reserve(regular, 2, at(2, 11), 2, 60);
        tm.reserve(regular, 2, at(3, 11), 2, 60);
        tm.reserve(regular, 2, at(4, 11), 2, 60);
        TableManager tmFinal = tm;
        check("upcoming limit: 4th booking refused", refusedBy("Upcoming limit", () -> tmFinal.reserve(regular, 2, at(5, 11), 2, 60)));
        check("double booking still refused", !accepts(() -> tmFinal.reserve(vip, 2, at(2, 11), 2, 60)));

        // 4.04 add a rule with no change to TableManager
        TableManager open = new TableManager(Arrays.asList(new Table(1, 4)));
        check("no rules: booking accepted", accepts(() -> open.reserve(regular, 1, at(2, 23), 2, 60)));
        TableManager noLate = new TableManager(Arrays.asList(new Table(1, 4)));
        noLate.addRule(new BookingRule() {
            @Override public String getName() { return "No late dinner"; }
            @Override public void check(BookingRequest r, TableManager t) {
                if (r.getWhen().toLocalTime().isAfter(LocalTime.of(20, 0)))
                    throw new BookingRuleException(getName(), "No bookings after 8 PM.");
            }
        });
        check("new rule applies at once", refusedBy("No late dinner", () -> noLate.reserve(regular, 1, at(2, 21), 2, 60)));
        check("new rule lets normal bookings through", accepts(() -> noLate.reserve(regular, 1, at(2, 12), 2, 60)));

        // 4.03 capacity
        TableManager cap = manager();
        Table t = cap.findFreeTable(at(2, 12), 60, 2);
        check("smallest fitting table chosen", t != null && t.getNumber() == 1);
        check("party of 3 gets a 4-seat table", cap.findFreeTable(at(2, 12), 60, 3).getSeats() == 4);
        check("party of 6 finds no table", cap.findFreeTable(at(2, 12), 60, 6) == null);

        // 4.03 queue: VIP first, then arrival order
        TableManager q = manager();
        Customer r1 = cust(CustomerType.REGULAR, 3), m1 = cust(CustomerType.MEMBER, 4), v1 = cust(CustomerType.VIP, 5),
                 r2 = cust(CustomerType.REGULAR, 6);
        q.getWaitingList().add(r1, 2);
        q.getWaitingList().add(m1, 2);
        q.getWaitingList().add(r2, 2);
        q.getWaitingList().add(v1, 2);
        check("queue: VIP, Member, Regular, Regular",
                q.getWaitingList().positionOf(v1) == 1 && q.getWaitingList().positionOf(m1) == 2
                        && q.getWaitingList().positionOf(r1) == 3 && q.getWaitingList().positionOf(r2) == 4);
        check("same customer cannot queue twice", !accepts(() -> q.getWaitingList().add(r1, 2)));
        LocalDateTime now = LocalDateTime.now().withHour(12).withMinute(0);
        Reservation seated = q.seatNext(now.plusDays(1));
        check("seatNext seats the VIP first", seated != null && seated.getCustomer() == v1);
        check("seated party leaves the queue", q.getWaitingList().size() == 3);

        // a big party blocked by tables does not block a smaller party behind it
        TableManager small = new TableManager(Arrays.asList(new Table(1, 2)));
        small.getWaitingList().add(vip, 4);
        small.getWaitingList().add(regular, 2);
        Reservation next = small.seatNext(at(2, 12));
        check("party too big for any table is skipped", next != null && next.getCustomer() == regular);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
