import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Transaction implements Printable {
    private final String id;
    private final Customer customer;
    private final LocalDateTime date;
    private String status;

    public Transaction(String id, Customer customer, String status) {
        this.id = id;
        this.customer = customer;
        this.status = status;
        this.date = LocalDateTime.now();
    }
    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDateText() {
        return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    public abstract double getTotal();
}
