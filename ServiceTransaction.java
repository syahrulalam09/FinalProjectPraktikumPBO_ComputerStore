import java.util.ArrayList;
import java.util.List;

public class ServiceTransaction extends Transaction implements Payable {
    private final String unit;
    private final String complaint;
    private String repairResult = "";
    private double serviceFee;
    private final List<CartItem> items = new ArrayList<>();
    private Payment payment;

    public ServiceTransaction(String id, Customer customer, String unit, String complaint) {
        super(id, customer, "DIPROSES");
        this.unit = unit;
        this.complaint = complaint;
    }
    public String getUnit() { return unit; }
    public String getComplaint() { return complaint; }
    public String getRepairResult() { return repairResult; }
    public void setRepairResult(String repairResult) { this.repairResult = repairResult; }
    public double getServiceFee() { return serviceFee; }
    public void setServiceFee(double serviceFee) { this.serviceFee = serviceFee; }
    public List<CartItem> getItems() { return items; }
    public void addItem(CartItem item) { items.add(item); }
    @Override public double getTotal() {
        double total = serviceFee;
        for (CartItem item : items) total += item.getSubtotal();
        return total;
    }
    @Override public void setPayment(Payment payment) { this.payment = payment; }
    @Override public Payment getPayment() { return payment; }
    @Override public void displaySummary() {
        System.out.println("[SERVIS] " + getId() + " | " + getCustomer().getName()
            + " | Unit: " + unit + " | Keluhan: " + complaint
            + " | " + getStatus() + " | Total: " + Money.format(getTotal()));
    }
}
