import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @BeforeEach
    void setUp() {
    }

    @Test
    void getName() {
        Product p = new Product("Widget", 9.99);
        assertEquals("Widget", p.getName());
    }

    @Test
    void getUnitPrice() {
        Product p = new Product("Widget", 9.99);
        assertEquals(9.99, p.getUnitPrice(), 0.001);
    }
}