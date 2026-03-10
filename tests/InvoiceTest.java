import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {
    private Invoice invoice;

    @BeforeEach
    void setUp() {
        invoice = new Invoice("Test Invoice", "Jane Doe\n456 Oak Ave\nDayton, OH 45401");
    }

    @Test
    void addLineItem() {
        LineItem li = new LineItem(new Product("Bolt", 0.50), 10);
        invoice.addLineItem(li);
        assertEquals(1, invoice.getLineItems().size());
    }

    @Test
    void getLineItems() {
        LineItem li = new LineItem(new Product("Widget", 9.99), 2);
        invoice.addLineItem(li);
        assertSame(li, invoice.getLineItems().get(0));
    }

    @Test
    void getTotalAmountDue() {
        invoice.addLineItem(new LineItem(new Product("Widget", 5.00), 3));
        assertEquals(15.00, invoice.getTotalAmountDue(), 0.001);
    }
}