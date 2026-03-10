import java.util.ArrayList;
import java.util.List;


public class Invoice {

    private String title;
    private String customerAddress;
    private List<LineItem> lineItems;

    public Invoice(String title, String customerAddress) {
        this.title = title;
        this.customerAddress = customerAddress;
        this.lineItems = new ArrayList<>();
    }

    public void addLineItem(LineItem lineItem) {
        lineItems.add(lineItem);
    }

    public List<LineItem> getLineItems() {
        return lineItems;
    }

    public double getTotalAmountDue() {
        double total = 0.0;
        for (LineItem item : lineItems) {
            total += item.getTotal();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        String divider = "=".repeat(65);
        String thinDivider = "-".repeat(65);

        sb.append(divider).append("\n");
        sb.append("  ").append(title).append("\n");
        sb.append(divider).append("\n");
        sb.append("  Bill To:\n");
        for (String line : customerAddress.split("\n")) {
            sb.append("    ").append(line).append("\n");
        }
        sb.append(thinDivider).append("\n");
        sb.append(String.format("%-25s  %5s  %10s  %12s\n",
                "Product", "Qty", "Unit Price", "Total"));
        sb.append(thinDivider).append("\n");
        for (LineItem item : lineItems) {
            sb.append(item.toString()).append("\n");
        }
        sb.append(thinDivider).append("\n");
        sb.append(String.format("%48s  Total Due: $%9.2f\n", "", getTotalAmountDue()));
        sb.append(divider).append("\n");

        return sb.toString();
    }
}