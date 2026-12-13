import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Customers waiting for a table. Order is decided by each customer's own queue priority
 * (VIP, then Member, then Regular), and by arrival order within the same priority.
 */
public class WaitingList {
    /** One waiting party. */
    public static class Entry {
        private final long arrival;
        private final Customer customer;
        private final int partySize;

        Entry(long arrival, Customer customer, int partySize) {
            this.arrival = arrival;
            this.customer = customer;
            this.partySize = partySize;
        }

        public Customer getCustomer() { return customer; }
        public int getPartySize() { return partySize; }
    }

    private final List<Entry> entries = new ArrayList<>();
    private long counter = 0;

    public void add(Customer customer, int partySize) {
        if (customer == null) throw new IllegalArgumentException("Customer is required.");
        if (partySize <= 0) throw new IllegalArgumentException("Party size must be at least 1.");
        for (Entry e : entries) {
            if (e.customer.getPhone().equals(customer.getPhone())) {
                throw new IllegalStateException("You are already on the waiting list.");
            }
        }
        entries.add(new Entry(counter++, customer, partySize));
    }

    /** Entries in serving order. */
    public List<Entry> getEntries() {
        List<Entry> sorted = new ArrayList<>(entries);
        sorted.sort((a, b) -> a.customer.getQueuePriority() != b.customer.getQueuePriority()
                ? Integer.compare(a.customer.getQueuePriority(), b.customer.getQueuePriority())
                : Long.compare(a.arrival, b.arrival));
        return Collections.unmodifiableList(sorted);
    }

    public int size() { return entries.size(); }

    /** 1-based place in the queue for this customer, or 0 if not waiting. */
    public int positionOf(Customer customer) {
        List<Entry> sorted = getEntries();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).customer.getPhone().equals(customer.getPhone())) return i + 1;
        }
        return 0;
    }

    void remove(Entry entry) { entries.remove(entry); }
}
