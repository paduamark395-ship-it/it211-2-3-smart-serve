/**
 * A person who places orders or reserves tables in Smart Serve.
 * Responsibility: hold and validate the customer's own details (shared by every type).
 * What differs between types (discount, queue priority, longest stay) is left abstract
 * and overridden by RegularCustomer, MemberCustomer and VipCustomer.
 */
public abstract class Customer {
    private final int id;
    private String name;
    private String phone;

    public Customer(int id, String name, String phone) {
        if (id <= 0) {
            throw new IllegalArgumentException("Customer id must be positive.");
        }
        this.id = id;
        setName(name);
        setPhone(phone);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("\\d{7,15}")) {
            throw new IllegalArgumentException("Phone must be 7 to 15 digits.");
        }
        this.phone = phone;
    }

    /** Share of the bill taken off, from 0.0 to 1.0. */
    public abstract double getDiscountRate();

    /** Position in the waiting queue: 1 is served first. */
    public abstract int getQueuePriority();

    /** Longest table stay this customer may book, in minutes. */
    public abstract int getMaxStayMinutes();

    /** Short name of the type, used in screens. */
    public abstract String getTypeLabel();

    /** Code saved in the data file (see CustomerType). */
    public abstract CustomerType getType();

    @Override
    public String toString() {
        return getTypeLabel() + " customer #" + id + ": " + name + " (" + phone + ")";
    }
}
