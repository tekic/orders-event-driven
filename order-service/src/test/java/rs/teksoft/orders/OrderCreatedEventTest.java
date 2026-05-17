package rs.teksoft.orders;

import rs.teksoft.orders.model.OrderCreatedEvent;
import rs.teksoft.orders.model.OrderRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderCreatedEventTest {

    @Test
    void createsEventFromRequest() {
        OrderCreatedEvent event = OrderCreatedEvent.from(new OrderRequest("123", "Item-1", 2));

        assertThat(event.orderId()).isEqualTo("123");
        assertThat(event.itemId()).isEqualTo("Item-1");
        assertThat(event.quantity()).isEqualTo(2);
        assertThat(event.createdAt()).isNotNull();
        assertThat(event.correlationId()).isNotBlank();
    }
}
