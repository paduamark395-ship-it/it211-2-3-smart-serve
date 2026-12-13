import java.time.LocalTime;

/** The whole stay must fall inside opening hours on one day. */
public class OpeningHoursRule implements BookingRule {
    private final LocalTime opens;
    private final LocalTime closes;

    public OpeningHoursRule(LocalTime opens, LocalTime closes) {
        if (opens == null || closes == null || !opens.isBefore(closes)) {
            throw new IllegalArgumentException("Opening time must be before closing time.");
        }
        this.opens = opens;
        this.closes = closes;
    }

    @Override public String getName() { return "Opening hours"; }

    @Override
    public void check(BookingRequest r, TableManager tables) {
        boolean sameDay = r.getWhen().toLocalDate().equals(r.getEnd().toLocalDate());
        if (!sameDay || r.getWhen().toLocalTime().isBefore(opens) || r.getEnd().toLocalTime().isAfter(closes)) {
            throw new BookingRuleException(getName(), "We are open " + opens + " to " + closes
                    + ". The whole stay must fit inside those hours.");
        }
    }
}
