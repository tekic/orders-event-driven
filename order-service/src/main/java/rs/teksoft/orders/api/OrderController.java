package rs.teksoft.orders.api;

import rs.teksoft.orders.api.dto.OrderAcceptedResponse;
import rs.teksoft.orders.messaging.OrderEventProducer;
import rs.teksoft.orders.model.OrderCreatedEvent;
import rs.teksoft.orders.model.OrderRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderEventProducer producer;

    public OrderController(OrderEventProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OrderAcceptedResponse createOrder(@Valid @RequestBody OrderRequest request) {
        OrderCreatedEvent event = OrderCreatedEvent.from(request);
        producer.publish(event);
        return new OrderAcceptedResponse(
                event.orderId(),
                "ACCEPTED",
                event.correlationId(),
                event.createdAt()
        );
    }
}
