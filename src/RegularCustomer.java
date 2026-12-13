/** Walk-in customer: no discount, normal queue place, stay up to 2 hours. */
public class RegularCustomer extends Customer {
    public RegularCustomer(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override public double getDiscountRate() { return 0.0; }
    @Override public int getQueuePriority() { return 3; }
    @Override public int getMaxStayMinutes() { return 120; }
    @Override public String getTypeLabel() { return "Regular"; }
    @Override public CustomerType getType() { return CustomerType.REGULAR; }
}
