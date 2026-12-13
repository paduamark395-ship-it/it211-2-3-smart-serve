/** A stay cannot be longer than the customer's type allows (Regular 120, Member 180, VIP 240). */
public class MaxStayRule implements BookingRule {
    @Override public String getName() { return "Max stay"; }

    @Override
    public void check(BookingRequest r, TableManager tables) {
        Customer c = r.getCustomer();
        if (r.getMinutes() > c.getMaxStayMinutes()) {
            throw new BookingRuleException(getName(), c.getTypeLabel() + " customers can stay up to "
                    + c.getMaxStayMinutes() + " minutes.");
        }
    }
}
