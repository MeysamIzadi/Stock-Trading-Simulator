package test;

import domain.asset.Stock;
import domain.order.*;
import domain.user.RegularUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Stock stock;
    private RegularUser user;

    @BeforeEach
    void setup() {
        stock = new Stock(
                "AAPL",
                "Apple Inc",
                new BigDecimal("100"),
                50);

        user = new RegularUser("Sisi",
                "Gama",
                "0123456789",
                "12345",
                "Tehran",
                new BigDecimal("10000"));
    }

    // ---------- Constructor tests ----------

    @Test
    void createValidOrder_success() {
        Order order = new Order(
                "1",
                stock,
                OrderType.BUY,
                user,
                new BigDecimal("100"),
                new BigDecimal("10")
        );

        assertEquals("1", order.getOrderId());
        assertEquals(OrderStatus.OPEN, order.getStatus());
        assertEquals(new BigDecimal("10"), order.getRemainingVolume());
    }

    @Test
    void constructor_invalidOrderId_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Order(
                        "",
                        stock,
                        OrderType.BUY,
                        user,
                        new BigDecimal("100"),
                        new BigDecimal("10")
                )
        );
    }

    @Test
    void constructor_negativePrice_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Order(
                        "1",
                        stock,
                        OrderType.BUY,
                        user,
                        new BigDecimal("-1"),
                        new BigDecimal("10")
                )
        );
    }

    @Test
    void constructor_nullStock_throwsException() {
        assertThrows(NullPointerException.class, () ->
                new Order(
                        "1",
                        null,
                        OrderType.BUY,
                        user,
                        new BigDecimal("100"),
                        new BigDecimal("10")
                )
        );
    }

    // ---------- fill tests ----------

    @Test
    void fill_partialVolume_orderRemainsOpen() {
        Order order = createSampleOrder();

        order.fill(new BigDecimal("4"));

        assertEquals(new BigDecimal("6"), order.getRemainingVolume());
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void fill_fullVolume_orderBecomesFilled() {
        Order order = createSampleOrder();

        order.fill(new BigDecimal("10"));

        assertEquals(BigDecimal.ZERO, order.getRemainingVolume());
        assertEquals(OrderStatus.FILLED, order.getStatus());
        assertTrue(order.isFilled());
    }

    @Test
    void fill_moreThanRemaining_throwsException() {
        Order order = createSampleOrder();

        assertThrows(IllegalArgumentException.class, () ->
                order.fill(new BigDecimal("20"))
        );
    }

    @Test
    void fill_onNonOpenOrder_throwsException() {
        Order order = createSampleOrder();
        order.cancel();

        assertThrows(IllegalStateException.class, () ->
                order.fill(new BigDecimal("1"))
        );
    }

    // ---------- cancel tests ----------

    @Test
    void cancel_openOrder_success() {
        Order order = createSampleOrder();

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancel_filledOrder_throwsException() {
        Order order = createSampleOrder();
        order.fill(new BigDecimal("10"));

        assertThrows(IllegalStateException.class, order::cancel);
    }

    // ---------- equals & hashCode ----------

    @Test
    void equals_sameOrderId_true() {
        Order o1 = createSampleOrder();
        Order o2 = new Order(
                "1",
                stock,
                OrderType.SELL,
                user,
                new BigDecimal("200"),
                new BigDecimal("5")
        );

        assertEquals(o1, o2);
        assertEquals(o1.hashCode(), o2.hashCode());
    }

    @Test
    void equals_differentOrderId_false() {
        Order o1 = createSampleOrder();
        Order o2 = new Order(
                "2",
                stock,
                OrderType.BUY,
                user,
                new BigDecimal("100"),
                new BigDecimal("10")
        );

        assertNotEquals(o1, o2);
    }

    // ---------- helper ----------

    private Order createSampleOrder() {
        return new Order(
                "1",
                stock,
                OrderType.BUY,
                user,
                new BigDecimal("100"),
                new BigDecimal("10")
        );
    }
}
