import java.time.LocalDateTime;

/** One customer may hold only a few upcoming reservations at a time. */
public class MaxUpcomingRule implements BookingRule {
    private final int max;

    public MaxUpcomingRule(int max) {
        if (max <= 0) throw new IllegalArgumentException("Limit must be positive.");
        this.max = max;
    }

    @Override public String getName() { return "Upcoming limit"; }

    @Override
    public void check(BookingRequest r, TableManager tables) {
        LocalDateTime now = LocalDateTime.now();
        int upcoming = 0;
        for (Reservation existing : tables.getReservationsOf(r.getCustomer())) {
            if (existing.getEndTime().isAfter(now) && !existing.isCheckedOut()) upcoming++;
        }
        if (upcoming >= max) {
            throw new BookingRuleException(getName(), "You already have " + max
                    + " upcoming reservations. Cancel one before booking another.");
        }
    }
}
