import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** The rules Smart Serve uses. Change this list to change the restaurant's policy. */
public final class BookingRules {
    private BookingRules() { }

    public static List<BookingRule> standard() {
        List<BookingRule> rules = new ArrayList<>();
        rules.add(new MaxStayRule());
        rules.add(new AdvanceBookingRule(30));
        rules.add(new MaxUpcomingRule(3));
        rules.add(new OpeningHoursRule(LocalTime.of(10, 0), LocalTime.of(22, 0)));
        return rules;
    }
}
