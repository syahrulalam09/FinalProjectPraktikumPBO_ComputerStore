import java.util.ArrayList;
import java.util.List;

public class SaleTransaction extends Transaction implements Payable {
    private final List<CartItem> items = new ArrayList<>();
    private Payment payment;

    public SaleTransaction(String id, Customer customer) {
        super(id, customer, "MENUNGGU PEMBAYARAN");
    }
    public void addItem(CartItem item) { items.add(item); }
    public List<CartItem> getItems() { return items; }
    @Override public double getTotal() {
        double total = 0;
        for (CartItem item : items) total += item.getSubtotal();
        return total;
    }
    @Override public void setPayment(Payment payment) { this.payment = payment; }
    @Override public Payment getPayment() { return payment; }
    @Override public void displaySummary() {
        System.out.println("[PENJUALAN] " + getId() + " | " + getCustomer().getName()
            + " | " + getDateText() + " | " + getStatus() + " | " + Money.format(getTotal()));
    }
}
