public class ProductService {
    private final DataStore data;
    public ProductService(DataStore data) { this.data = data; }

    public void showProducts() {
        System.out.println("\nKODE  | NAMA PRODUK             | HARGA       | STOK");
        System.out.println("-------------------------------------------------------");
        if (data.getProducts().isEmpty()) {
            System.out.println("Belum ada produk.");
            return;
        }
        for (Product p : data.getProducts()) {
            System.out.printf("%-5s | %-23s | %-11s | %d%n",
                p.getCode(), p.getName(), Money.format(p.getPrice()), p.getStock());
        }
    }
    public Product findByCode(String code) {
        for (Product p : data.getProducts()) {
            if (p.getCode().equalsIgnoreCase(code)) return p;
        }
        return null;
    }
    public void addProduct(Product product) { data.addProduct(product); }
    public boolean deleteProduct(String code) {
        Product product = findByCode(code);
        return product != null && data.getProducts().remove(product);
    }
}
