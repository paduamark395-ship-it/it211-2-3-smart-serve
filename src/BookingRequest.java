import java.time.LocalDateTime;

/** What a customer is asking for when booking a table. Rules read it; nobody changes it. */
public class BookingRequest {
    private final Customer customer;
    private final Table table;
    private final LocalDateTime when;
    private final int partySize;
    private final int minutes;

    public BookingRequest(Customer customer, Table table, LocalDateTime when, int partySize, int minutes) {
        this.customer = customer;
        this.table = table;
        this.when = when;
        this.partySize = partySize;
        this.minutes = minutes;
    }

    public Customer getCustomer() { return customer; }
    public Table getTable() { return table; }
    public LocalDateTime getWhen() { return when; }
    public int getPartySize() { return partySize; }
    public int getMinutes() { return minutes; }
    public LocalDateTime getEnd() { return when.plusMinutes(minutes); }
}
