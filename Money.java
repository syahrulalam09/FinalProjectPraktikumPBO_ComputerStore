import java.text.NumberFormat;
import java.util.Locale;

public class Money {
    private static final NumberFormat FORMAT =
        NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private Money() {}
    public static String format(double amount) {
        FORMAT.setMaximumFractionDigits(0);
        return FORMAT.format(amount);
    }
}
