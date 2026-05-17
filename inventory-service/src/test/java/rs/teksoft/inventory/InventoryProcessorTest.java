package rs.teksoft.inventory;

import rs.teksoft.inventory.model.InventoryItem;
import rs.teksoft.inventory.model.InventoryReservationResultEvent;
import rs.teksoft.inventory.model.InventoryReservationStatus;
import rs.teksoft.inventory.model.OrderCreatedEvent;
import rs.teksoft.inventory.repository.InventoryItemRepository;
import rs.teksoft.inventory.repository.InventoryReservationRepository;
import rs.teksoft.inventory.service.InventoryProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(InventoryProcessor.class)
class InventoryProcessorTest {

    @Autowired
    private InventoryProcessor processor;

    @Autowired
    private InventoryItemRepository itemRepository;

    @Autowired
    private InventoryReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
    }

    @Test
    void reservesInventoryWhenStockIsAvailable() {
        InventoryReservationResultEvent result = processor.process(order("order-1", "Item-1", 2));

        assertThat(result.status()).isEqualTo(InventoryReservationStatus.RESERVED);
        assertThat(result.reason()).isNull();

        InventoryItem item = itemRepository.findByItemId("Item-1").orElseThrow();
        assertThat(item.getAvailableQuantity()).isEqualTo(8);
        assertThat(item.getReservedQuantity()).isEqualTo(2);
    }

    @Test
    void rejectsOrderWhenStockIsInsufficient() {
        InventoryReservationResultEvent result = processor.process(order("order-2", "Item-3", 1));

        assertThat(result.status()).isEqualTo(InventoryReservationStatus.REJECTED);
        assertThat(result.reason()).isEqualTo("Insufficient inventory");
    }

    @Test
    void rejectsOrderWhenItemDoesNotExist() {
        InventoryReservationResultEvent result = processor.process(order("order-3", "Missing", 1));

        assertThat(result.status()).isEqualTo(InventoryReservationStatus.REJECTED);
        assertThat(result.reason()).isEqualTo("Item does not exist");
    }

    @Test
    void duplicateOrderDoesNotReserveInventoryTwice() {
        InventoryReservationResultEvent first = processor.process(order("order-4", "Item-1", 2));
        InventoryReservationResultEvent second = processor.process(order("order-4", "Item-1", 2));

        assertThat(first.status()).isEqualTo(InventoryReservationStatus.RESERVED);
        assertThat(second.status()).isEqualTo(InventoryReservationStatus.DUPLICATE);

        InventoryItem item = itemRepository.findByItemId("Item-1").orElseThrow();
        assertThat(item.getAvailableQuantity()).isEqualTo(8);
        assertThat(item.getReservedQuantity()).isEqualTo(2);
    }

    private OrderCreatedEvent order(String orderId, String itemId, int quantity) {
        return new OrderCreatedEvent(orderId, itemId, quantity, Instant.now(), "corr-" + orderId);
    }
}
