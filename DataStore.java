import java.util.ArrayList;
import java.util.List;

// Singleton: satu tempat penyimpanan data selama aplikasi berjalan.
public class DataStore {
    private static final DataStore INSTANCE = new DataStore();
    private final List<Product> products = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();

    private DataStore() {}
    public static DataStore getInstance() { return INSTANCE; }
    public List<Product> getProducts() { return products; }
    public List<Transaction> getTransactions() { return transactions; }
    public void addProduct(Product product) { products.add(product); }
    public void addTransaction(Transaction transaction) { transactions.add(transaction); }
}
