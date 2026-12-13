/**
 * One rule a booking must follow. TableManager runs every registered rule and does not know
 * what any of them check, so a new rule is a new class plus one addRule call - no edits to
 * TableManager, Reservation or the consoles.
 */
public interface BookingRule {
    /** Short name, shown in staff views and in error details. */
    String getName();

    /** Returns quietly if the booking is fine; throws BookingRuleException if it is not. */
    void check(BookingRequest request, TableManager tables);
}
