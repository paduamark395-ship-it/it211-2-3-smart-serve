/** Member: 10% off, served ahead of regular customers, stay up to 3 hours. */
public class MemberCustomer extends Customer {
    public MemberCustomer(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override public double getDiscountRate() { return 0.10; }
    @Override public int getQueuePriority() { return 2; }
    @Override public int getMaxStayMinutes() { return 180; }
    @Override public String getTypeLabel() { return "Member"; }
    @Override public CustomerType getType() { return CustomerType.MEMBER; }
}
