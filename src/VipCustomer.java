/** VIP: 15% off, served first, stay up to 4 hours. */
public class VipCustomer extends Customer {
    public VipCustomer(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override public double getDiscountRate() { return 0.15; }
    @Override public int getQueuePriority() { return 1; }
    @Override public int getMaxStayMinutes() { return 240; }
    @Override public String getTypeLabel() { return "VIP"; }
    @Override public CustomerType getType() { return CustomerType.VIP; }
}
