package eu.openvalue.examples.cleancode.solved;

import eu.openvalue.examples.cleancode.solved.OrderItem;
import eu.openvalue.examples.cleancode.solved.OrderProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrderProcessorTest {

    private static final String CUSTOMER_EMAIL = "customer@example.com";

    private OrderProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new OrderProcessor();
    }

    // --- Happy flow ---

    @Test
    void givenValidOrderWithNoPromo_whenProcessingOrder_thenReturnsReceipt() {
        // given
        List<OrderItem> items = List.of(physicalItem("Book", 20.00, 3));

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("ORDER RECEIPT"));
        assertTrue(receipt.contains(CUSTOMER_EMAIL));
        assertTrue(receipt.contains("Book"));
    }

    @Test
    void givenOrderTotalAboveShippingThreshold_whenProcessingOrder_thenShippingIsFree() {
        // given — 3 items at 50.00 = 150.00, above the 100.00 threshold
        List<OrderItem> items = List.of(physicalItem(50.00, 3));

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("Shipping: FREE"));
    }

    @Test
    void givenOrderTotalBelowShippingThreshold_whenProcessingOrder_thenShippingCostIsAdded() {
        // given — 1 item at 10.00, below the 100.00 threshold
        List<OrderItem> items = List.of(physicalItem(10.00, 1));

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("Shipping: 4.99"));
    }

    @Test
    void givenSave10PromoCode_whenProcessingOrder_thenTenPercentDiscountApplied() {
        // given — 1 item at 200.00, SAVE10 takes 10% off = 180.00
        List<OrderItem> items = List.of(physicalItem(200.00, 1));

        // when
        String receipt = processAndGetReceipt(items, "SAVE10");

        // then
        assertTrue(receipt.contains("Subtotal: 180.00"));
    }

    @Test
    void givenSave20PromoCode_whenProcessingOrder_thenTwentyPercentDiscountApplied() {
        // given — 1 item at 200.00, SAVE20 takes 20% off = 160.00
        List<OrderItem> items = List.of(physicalItem(200.00, 1));

        // when
        String receipt = processAndGetReceipt(items, "SAVE20");

        // then
        assertTrue(receipt.contains("Subtotal: 160.00"));
    }

    @Test
    void givenMultipleItems_whenProcessingOrder_thenReceiptListsAllItems() {
        // given
        List<OrderItem> items = List.of(
                physicalItem("Book", 15.00, 2),
                digitalItem("eBook", 10.00, 1)
        );

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("Book"));
        assertTrue(receipt.contains("eBook"));
    }

    // --- Unhappy flow ---

    @Test
    void givenNullEmail_whenProcessingOrder_thenReturnsEmpty() {
        // given
        List<OrderItem> items = List.of(physicalItem(10.00, 1));

        // when
        Optional<String> result = processor.processOrder(null, items, null);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void givenBlankEmail_whenProcessingOrder_thenReturnsEmpty() {
        // given
        List<OrderItem> items = List.of(physicalItem(10.00, 1));

        // when
        Optional<String> result = processor.processOrder("   ", items, null);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void givenEmptyEmail_whenProcessingOrder_thenReturnsEmpty() {
        // given
        List<OrderItem> items = List.of(physicalItem(10.00, 1));

        // when
        Optional<String> result = processor.processOrder("", items, null);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void givenNullItemList_whenProcessingOrder_thenReturnsEmpty() {
        // given / when
        Optional<String> result = processor.processOrder(CUSTOMER_EMAIL, null, null);

        // then
        assertTrue(result.isEmpty());
    }

    @Test
    void givenEmptyItemList_whenProcessingOrder_thenReturnsEmpty() {
        // given / when
        Optional<String> result = processor.processOrder(CUSTOMER_EMAIL, List.of(), null);

        // then
        assertTrue(result.isEmpty());
    }

    // --- Edge cases ---

    @Test
    void givenUnknownPromoCode_whenProcessingOrder_thenNoDiscountApplied() {
        // given — 1 item at 200.00, unknown promo has no effect
        List<OrderItem> items = List.of(physicalItem(200.00, 1));

        // when
        String receipt = processAndGetReceipt(items, "INVALID");

        // then
        assertTrue(receipt.contains("Subtotal: 200.00"));
    }

    @Test
    void givenOrderTotalExactlyAtShippingThreshold_whenProcessingOrder_thenShippingCostIsCharged() {
        // given — threshold is > 100, so exactly 100.00 does not qualify for free shipping
        List<OrderItem> items = List.of(physicalItem(100.00, 1));

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("Shipping: 4.99"));
    }

    @Test
    void givenOrderTotalOneAboveShippingThreshold_whenProcessingOrder_thenShippingIsFree() {
        // given
        List<OrderItem> items = List.of(physicalItem(101.00, 1));

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("Shipping: FREE"));
    }

    @Test
    void givenPromoCodeDropsTotalBelowShippingThreshold_whenProcessingOrder_thenShippingIsCharged() {
        // given — 110.00 with SAVE20 = 88.00, which is below the threshold
        List<OrderItem> items = List.of(physicalItem(110.00, 1));

        // when
        String receipt = processAndGetReceipt(items, "SAVE20");

        // then
        assertTrue(receipt.contains("Subtotal: 88.00"));
        assertTrue(receipt.contains("Shipping: 4.99"));
        assertTrue(receipt.contains("Total:    92.99"));
    }

    @Test
    void givenNullPromoCode_whenProcessingOrder_thenNoDiscountApplied() {
        // given
        List<OrderItem> items = List.of(physicalItem(200.00, 1));

        // when
        String receipt = processAndGetReceipt(items, null);

        // then
        assertTrue(receipt.contains("Subtotal: 200.00"));
    }

    // --- Helpers ---

    private String processAndGetReceipt(List<OrderItem> items, String promoCode) {
        Optional<String> result = processor.processOrder(CUSTOMER_EMAIL, items, promoCode);
        assertTrue(result.isPresent(), "Expected a receipt but got empty");
        return result.get();
    }

    private OrderItem physicalItem(double price, int quantity) {
        return new OrderItem("item", price, quantity, OrderItem.ItemType.PHYSICAL);
    }

    private OrderItem physicalItem(String name, double price, int quantity) {
        return new OrderItem(name, price, quantity, OrderItem.ItemType.PHYSICAL);
    }

    private OrderItem digitalItem(String name, double price, int quantity) {
        return new OrderItem(name, price, quantity, OrderItem.ItemType.DIGITAL);
    }
}
