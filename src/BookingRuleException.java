/** A booking was refused by a rule. The message is safe to show the customer as it is. */
public class BookingRuleException extends IllegalStateException {
    private final String ruleName;

    public BookingRuleException(String ruleName, String message) {
        super(message);
        this.ruleName = ruleName;
    }

    public String getRuleName() { return ruleName; }
}
