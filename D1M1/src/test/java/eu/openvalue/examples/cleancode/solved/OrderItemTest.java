package eu.openvalue.examples.cleancode.solved;

import eu.openvalue.examples.cleancode.solved.OrderItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    // --- calculateSubtotal ---

    @Test
    void givenPhysicalItem_whenCalculatingSubtotal_thenReturnsPriceTimesQuantity() {
        // given
        OrderItem item = physicalItem(10.00, 2);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        assertEquals(20.00, subtotal, 0.001);
    }

    @Test
    void givenDigitalItem_whenCalculatingSubtotal_thenAppliesFivePercentDiscount() {
        // given
        OrderItem item = digitalItem(10.00, 2);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        // 10 * 2 = 20, then * 0.95 = 19.0
        assertEquals(19.00, subtotal, 0.001);
    }

    @Test
    void givenPhysicalItemWithQuantityAboveBulkThreshold_whenCalculatingSubtotal_thenAppliesTenPercentDiscount() {
        // given
        OrderItem item = physicalItem(5.00, 11);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        // 5 * 11 = 55, then * 0.90 = 49.5
        assertEquals(49.50, subtotal, 0.001);
    }

    @Test
    void givenDigitalItemWithQuantityAboveBulkThreshold_whenCalculatingSubtotal_thenAppliesBothDiscounts() {
        // given
        OrderItem item = digitalItem(10.00, 11);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        // 10 * 11 = 110, then * 0.95 = 104.5, then * 0.90 = 94.05
        assertEquals(94.05, subtotal, 0.001);
    }

    @Test
    void givenPhysicalItemWithQuantityExactlyAtBulkThreshold_whenCalculatingSubtotal_thenNoBulkDiscount() {
        // given — bulk discount requires quantity > 10, so exactly 10 does not qualify
        OrderItem item = physicalItem(5.00, 10);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        assertEquals(50.00, subtotal, 0.001);
    }

    @Test
    void givenPhysicalItemWithQuantityOneAboveBulkThreshold_whenCalculatingSubtotal_thenBulkDiscountApplied() {
        // given
        OrderItem item = physicalItem(5.00, 11);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        assertEquals(49.50, subtotal, 0.001);
    }

    @Test
    void givenSingleItem_whenCalculatingSubtotal_thenNoDiscountsApplied() {
        // given
        OrderItem item = physicalItem(1.50, 1);

        // when
        double subtotal = item.calculateSubtotal();

        // then
        assertEquals(1.50, subtotal, 0.001);
    }

    // --- getters ---

    @Test
    void givenOrderItem_whenAccessingGetters_thenReturnsConstructorValues() {
        // given
        OrderItem item = new OrderItem("Gadget", 9.99, 3, OrderItem.ItemType.DIGITAL);

        // when / then
        assertEquals("Gadget", item.getName());
        assertEquals(9.99, item.getPrice(), 0.001);
        assertEquals(3, item.getQuantity());
        assertEquals(OrderItem.ItemType.DIGITAL, item.getType());
    }

    // --- Helpers ---

    private OrderItem physicalItem(double price, int quantity) {
        return new OrderItem("item", price, quantity, OrderItem.ItemType.PHYSICAL);
    }

    private OrderItem digitalItem(double price, int quantity) {
        return new OrderItem("item", price, quantity, OrderItem.ItemType.DIGITAL);
    }
}
