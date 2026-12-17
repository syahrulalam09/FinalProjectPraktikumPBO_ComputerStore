public class ReceiptPrinter {
    public void printSaleReceipt(SaleTransaction sale) {
        System.out.println("\n========================================");
        System.out.println("          STRUK PENJUALAN");
        System.out.println("========================================");
        System.out.println("ID        : " + sale.getId());
        System.out.println("Tanggal   : " + sale.getDateText());
        System.out.println("Pelanggan : " + sale.getCustomer().getName());
        System.out.println("----------------------------------------");
        for (CartItem item : sale.getItems()) {
            System.out.println(item.getProductName() + " x" + item.getQuantity()
                + " = " + Money.format(item.getSubtotal()));
        }
        System.out.println("----------------------------------------");
        System.out.println("TOTAL     : " + Money.format(sale.getTotal()));
        System.out.println("Bayar     : " + sale.getPayment().getMethod());
        System.out.println("Status    : " + sale.getStatus());
        System.out.println("========================================");
    }

    public void printServiceReceipt(ServiceTransaction service) {
        System.out.println("\n========================================");
        System.out.println("          TANDA TERIMA SERVIS");
        System.out.println("========================================");
        System.out.println("ID        : " + service.getId());
        System.out.println("Pelanggan : " + service.getCustomer().getName());
        System.out.println("Unit      : " + service.getUnit());
        System.out.println("Keluhan   : " + service.getComplaint());
        System.out.println("Status    : " + service.getStatus());
        System.out.println("Simpan tanda terima ini untuk pengambilan.");
        System.out.println("========================================");
    }

    public void printCompletedServiceReceipt(ServiceTransaction service) {
        System.out.println("\n========================================");
        System.out.println("          BUKTI SERVIS SELESAI");
        System.out.println("========================================");
        System.out.println("ID        : " + service.getId());
        System.out.println("Pelanggan : " + service.getCustomer().getName());
        System.out.println("Unit      : " + service.getUnit());
        System.out.println("Hasil     : " + service.getRepairResult());
        for (CartItem item : service.getItems()) {
            System.out.println(item.getProductName() + " x" + item.getQuantity()
                + " = " + Money.format(item.getSubtotal()));
        }
        System.out.println("Biaya jasa: " + Money.format(service.getServiceFee()));
        System.out.println("TOTAL     : " + Money.format(service.getTotal()));
        System.out.println("Bayar     : " + service.getPayment().getMethod());
        System.out.println("Status    : " + service.getStatus());
        System.out.println("========================================");
    }
}
