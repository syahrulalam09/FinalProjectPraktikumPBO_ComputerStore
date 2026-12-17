public class TransactionService {
    private final DataStore data;
    private int counter = 1;

    public TransactionService(DataStore data) { this.data = data; }

    public String nextId() {
        return String.format("TRX%03d", counter++);
    }
    public ServiceTransaction findServiceById(String id) {
        for (Transaction transaction : data.getTransactions()) {
            if (transaction instanceof ServiceTransaction && transaction.getId().equalsIgnoreCase(id)) {
                return (ServiceTransaction) transaction;
            }
        }
        return null;
    }
}
