public class CartItem {
    private final Product product;
    private final int quantity;
    private final double unitPrice;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return unitPrice * quantity; }
    public String getProductName() { return product.getName(); }
}
