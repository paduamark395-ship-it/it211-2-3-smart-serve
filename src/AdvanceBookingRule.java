import java.time.LocalDateTime;

/** A table cannot be booked more than a set number of days ahead. */
public class AdvanceBookingRule implements BookingRule {
    private final int maxDays;

    public AdvanceBookingRule(int maxDays) {
        if (maxDays <= 0) throw new IllegalArgumentException("Days ahead must be positive.");
        this.maxDays = maxDays;
    }

    @Override public String getName() { return "Advance booking"; }

    @Override
    public void check(BookingRequest r, TableManager tables) {
        if (r.getWhen().isAfter(LocalDateTime.now().plusDays(maxDays))) {
            throw new BookingRuleException(getName(), "Tables can only be booked up to " + maxDays + " days ahead.");
        }
    }
}
