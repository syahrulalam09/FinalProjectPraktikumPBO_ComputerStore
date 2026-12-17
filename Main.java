import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        App app = new App(scanner);
        app.run();
        scanner.close();
    }
}

class App {
    private final Scanner scanner;
    private final DataStore data = DataStore.getInstance();
    private final ProductService productService = new ProductService(data);
    private final TransactionService transactionService = new TransactionService(data);
    private final ReceiptPrinter printer = new ReceiptPrinter();

    public App(Scanner scanner) {
        this.scanner = scanner;
        seedProducts();
    }

    private void seedProducts() {
        if (data.getProducts().isEmpty()) {
            data.addProduct(new Product("P001", "Mouse Logitech", 85000, 10));
            data.addProduct(new Product("P002", "Keyboard Mechanical", 250000, 5));
            data.addProduct(new Product("P003", "RAM 8GB DDR4", 220000, 8));
            data.addProduct(new Product("P004", "SSD 256GB", 350000, 6));
        }
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n========================================");
            System.out.println("       SISTEM KASIR TOKO KOMPUTER");
            System.out.println("========================================");
            System.out.println("1. Buat Transaksi");
            System.out.println("2. Daftar Servis");
            System.out.println("3. Daftar Produk");
            System.out.println("4. Histori Transaksi");
            System.out.println("0. Keluar");
            int choice = InputHelper.readInt(scanner, "Pilih menu: ");
            switch (choice) {
                case 1: createTransactionMenu(); break;
                case 2: serviceListMenu(); break;
                case 3: productMenu(); break;
                case 4: showHistory(); break;
                case 0:
                    running = false;
                    System.out.println("Terima kasih. Program selesai.");
                    break;
                default: System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private void createTransactionMenu() {
        System.out.println("\n--- BUAT TRANSAKSI ---");
        System.out.println("1. Penjualan");
        System.out.println("2. Servis");
        System.out.println("0. Kembali");
        int choice = InputHelper.readInt(scanner, "Pilih: ");
        if (choice == 1) createSale();
        else if (choice == 2) createService();
    }

    private void createSale() {
        String customerName = InputHelper.readText(scanner, "Nama pelanggan: ");
        Customer customer = new Customer(customerName);
        SaleTransaction sale = new SaleTransaction(transactionService.nextId(), customer);

        boolean adding = true;
        while (adding) {
            productService.showProducts();
            String code = InputHelper.readText(scanner, "Masukkan kode produk (0 untuk selesai): ");
            if (code.equals("0")) {
                adding = false;
            } else {
                Product product = productService.findByCode(code);
                if (product == null) {
                    System.out.println("Produk tidak ditemukan.");
                } else {
                    int qty = InputHelper.readInt(scanner, "Jumlah: ");
                    if (qty <= 0) {
                        System.out.println("Jumlah harus lebih dari 0.");
                    } else if (qty > product.getStock()) {
                        System.out.println("Stok tidak mencukupi. Stok tersedia: " + product.getStock());
                    } else {
                        sale.addItem(new CartItem(product, qty));
                        product.setStock(product.getStock() - qty);
                        System.out.println("Produk ditambahkan.");
                    }
                }
            }
        }

        if (sale.getItems().isEmpty()) {
            System.out.println("Transaksi dibatalkan karena belum ada produk.");
            return;
        }

        System.out.println("Total belanja: " + Money.format(sale.getTotal()));
        Payment payment = createPayment(sale.getTotal());
        if (payment != null && InputHelper.confirm(scanner, "Konfirmasi pembayaran? (y/n): ")) {
            sale.setPayment(payment);
            sale.setStatus("LUNAS");
            data.addTransaction(sale);
            printer.printSaleReceipt(sale);
        } else {
            for (CartItem item : sale.getItems()) {
                item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
            }
            System.out.println("Pembayaran dibatalkan. Stok dikembalikan.");
        }
    }

    private void createService() {
        String customerName = InputHelper.readText(scanner, "Nama pelanggan: ");
        String unit = InputHelper.readText(scanner, "Unit/perangkat: ");
        String complaint = InputHelper.readText(scanner, "Keluhan: ");
        ServiceTransaction service = new ServiceTransaction(
            transactionService.nextId(), new Customer(customerName), unit, complaint
        );
        data.addTransaction(service);
        printer.printServiceReceipt(service);
    }

    private Payment createPayment(double amount) {
        System.out.println("\n--- PEMBAYARAN ---");
        System.out.println("Total: " + Money.format(amount));
        System.out.println("1. Tunai");
        System.out.println("2. Transfer");
        System.out.println("3. QRIS");
        int option = InputHelper.readInt(scanner, "Pilih metode pembayaran: ");
        String method;
        if (option == 1) method = "Tunai";
        else if (option == 2) method = "Transfer";
        else if (option == 3) method = "QRIS";
        else {
            System.out.println("Metode pembayaran tidak valid.");
            return null;
        }
        return new Payment(method, amount);
    }

    private void serviceListMenu() {
        System.out.println("\n--- DAFTAR SERVIS DIPROSES ---");
        boolean found = false;
        for (Transaction transaction : data.getTransactions()) {
            if (transaction instanceof ServiceTransaction) {
                ServiceTransaction service = (ServiceTransaction) transaction;
                if (service.getStatus().equals("DIPROSES")) {
                    service.displaySummary();
                    found = true;
                }
            }
        }
        if (!found) {
            System.out.println("Tidak ada servis yang sedang diproses.");
            return;
        }

        String id = InputHelper.readText(scanner, "Masukkan ID servis (0 untuk kembali): ");
        if (id.equals("0")) return;
        ServiceTransaction service = transactionService.findServiceById(id);
        if (service == null || !service.getStatus().equals("DIPROSES")) {
            System.out.println("Servis tidak ditemukan atau bukan berstatus DIPROSES.");
            return;
        }

        System.out.println("1. Selesai");
        System.out.println("2. Batal");
        int statusChoice = InputHelper.readInt(scanner, "Pilih status: ");
        if (statusChoice == 2) {
            if (InputHelper.confirm(scanner, "Batalkan servis ini? (y/n): ")) {
                service.setStatus("BATAL");
                System.out.println("Servis berhasil dibatalkan.");
            }
            return;
        }
        if (statusChoice != 1) {
            System.out.println("Pilihan tidak valid.");
            return;
        }

        service.setRepairResult(InputHelper.readText(scanner, "Hasil perbaikan: "));
        boolean useProduct = InputHelper.confirm(scanner, "Menggunakan produk toko? (y/n): ");
        if (useProduct) {
            boolean adding = true;
            while (adding) {
                productService.showProducts();
                String code = InputHelper.readText(scanner, "Kode produk (0 untuk selesai): ");
                if (code.equals("0")) {
                    adding = false;
                } else {
                    Product product = productService.findByCode(code);
                    if (product == null) {
                        System.out.println("Produk tidak ditemukan.");
                    } else {
                        int qty = InputHelper.readInt(scanner, "Jumlah: ");
                        if (qty <= 0 || qty > product.getStock()) {
                            System.out.println("Jumlah tidak valid atau stok tidak cukup.");
                        } else {
                            service.addItem(new CartItem(product, qty));
                            product.setStock(product.getStock() - qty);
                            System.out.println("Produk ditambahkan.");
                        }
                    }
                }
            }
        }

        double serviceFee = InputHelper.readDouble(scanner, "Biaya servis (Rp): ");
        if (serviceFee < 0) {
            System.out.println("Biaya tidak boleh negatif. Data servis dikembalikan ke status DIPROSES.");
            for (CartItem item : service.getItems()) {
                item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
            }
            service.getItems().clear();
            service.setRepairResult("");
            service.setServiceFee(0);
            return;
        }
        service.setServiceFee(serviceFee);
        System.out.println("Total biaya servis: " + Money.format(service.getTotal()));
        Payment payment = createPayment(service.getTotal());
        if (payment != null && InputHelper.confirm(scanner, "Konfirmasi pembayaran? (y/n): ")) {
            service.setPayment(payment);
            service.setStatus("SELESAI");
            printer.printCompletedServiceReceipt(service);
        } else {
            for (CartItem item : service.getItems()) {
                item.getProduct().setStock(item.getProduct().getStock() + item.getQuantity());
            }
            service.getItems().clear();
            service.setRepairResult("");
            service.setServiceFee(0);
            System.out.println("Pembayaran dibatalkan. Servis tetap DIPROSES dan stok dikembalikan.");
        }
    }

    private void productMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- DAFTAR PRODUK ---");
            System.out.println("1. Tampilkan produk");
            System.out.println("2. Tambah produk");
            System.out.println("3. Ubah produk");
            System.out.println("4. Hapus produk");
            System.out.println("0. Kembali");
            int choice = InputHelper.readInt(scanner, "Pilih: ");
            switch (choice) {
                case 1: productService.showProducts(); break;
                case 2:
                    String code = InputHelper.readText(scanner, "Kode produk: ");
                    if (productService.findByCode(code) != null) {
                        System.out.println("Kode sudah digunakan.");
                        break;
                    }
                    String name = InputHelper.readText(scanner, "Nama produk: ");
                    double price = InputHelper.readDouble(scanner, "Harga: ");
                    int stock = InputHelper.readInt(scanner, "Stok: ");
                    if (price < 0 || stock < 0) System.out.println("Harga/stok tidak boleh negatif.");
                    else {
                        productService.addProduct(new Product(code, name, price, stock));
                        System.out.println("Produk berhasil ditambahkan.");
                    }
                    break;
                case 3:
                    productService.showProducts();
                    String editCode = InputHelper.readText(scanner, "Kode produk yang diubah: ");
                    Product edit = productService.findByCode(editCode);
                    if (edit == null) {
                        System.out.println("Produk tidak ditemukan.");
                    } else {
                        edit.setName(InputHelper.readText(scanner, "Nama baru: "));
                        double newPrice = InputHelper.readDouble(scanner, "Harga baru: ");
                        int newStock = InputHelper.readInt(scanner, "Stok baru: ");
                        if (newPrice < 0 || newStock < 0) System.out.println("Harga/stok tidak boleh negatif.");
                        else {
                            edit.setPrice(newPrice);
                            edit.setStock(newStock);
                            System.out.println("Produk berhasil diubah.");
                        }
                    }
                    break;
                case 4:
                    productService.showProducts();
                    String deleteCode = InputHelper.readText(scanner, "Kode produk yang dihapus: ");
                    if (productService.deleteProduct(deleteCode)) System.out.println("Produk dihapus.");
                    else System.out.println("Produk tidak ditemukan.");
                    break;
                case 0: back = true; break;
                default: System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private void showHistory() {
        System.out.println("\n--- HISTORI TRANSAKSI ---");
        if (data.getTransactions().isEmpty()) {
            System.out.println("Belum ada transaksi.");
            return;
        }
        // Dynamic dispatch: method yang dipanggil mengikuti objek sebenarnya.
        for (Transaction transaction : data.getTransactions()) {
            transaction.displaySummary();
        }
    }
}
