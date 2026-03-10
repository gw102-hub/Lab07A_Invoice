import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LineItemTest {
    private Product product;
    @BeforeEach
    void setUp() {
        product = new Product("Widget", 5.00);
    }

    @Test
    void getProduct() {
        LineItem li = new LineItem(product, 3);
        assertSame(product, li.getProduct());
    }

    @Test
    void getQuantity() {
        LineItem li = new LineItem(product, 7);
        assertEquals(7, li.getQuantity());
    }

    @Test
    void getTotal() {
        LineItem li = new LineItem(product, 3);
        assertEquals(15.00, li.getTotal(), 0.001);
    }
}