/**
 * The kinds of customer. Each constant knows how to build its own Customer, so the rest of
 * the program never checks the type: it asks the constant (menu choice, saved code) to create it.
 */
public enum CustomerType {
    REGULAR("Regular") {
        @Override public Customer create(int id, String name, String phone) { return new RegularCustomer(id, name, phone); }
    },
    MEMBER("Member") {
        @Override public Customer create(int id, String name, String phone) { return new MemberCustomer(id, name, phone); }
    },
    VIP("VIP") {
        @Override public Customer create(int id, String name, String phone) { return new VipCustomer(id, name, phone); }
    };

    private final String label;

    CustomerType(String label) { this.label = label; }

    public String getLabel() { return label; }

    public abstract Customer create(int id, String name, String phone);

    /** Type for a saved code; a missing or unknown code means REGULAR (older save files). */
    public static CustomerType fromCode(String code) {
        for (CustomerType t : values()) {
            if (t.name().equalsIgnoreCase(code)) return t;
        }
        return REGULAR;
    }
}
