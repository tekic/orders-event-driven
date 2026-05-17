package rs.teksoft.inventory;

import rs.teksoft.inventory.model.InventoryReservationResultEvent;
import rs.teksoft.inventory.model.InventoryReservationStatus;
import rs.teksoft.inventory.model.OrderCreatedEvent;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.kafka.consumer.group-id=inventory-service-embedded-test",
        "spring.datasource.url=jdbc:h2:mem:inventory-kafka-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=false"
})
@EmbeddedKafka(
        partitions = 1,
        topics = {"orders.created", "orders.created.DLT", "inventory.reservations"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
@DirtiesContext
class InventoryKafkaFlowTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Test
    void consumesOrderAndPublishesInventoryResult() {
        try (Consumer<String, InventoryReservationResultEvent> consumer = resultConsumer()) {
            embeddedKafka.consumeFromAnEmbeddedTopic(consumer, "inventory.reservations");

            OrderCreatedEvent event = new OrderCreatedEvent(
                    "embedded-order-1",
                    "Item-1",
                    2,
                    Instant.now(),
                    "embedded-correlation-1"
            );
            kafkaTemplate.send("orders.created", event.orderId(), event);

            ConsumerRecord<String, InventoryReservationResultEvent> record = KafkaTestUtils.getSingleRecord(
                    consumer,
                    "inventory.reservations"
            );

            assertThat(record.value().orderId()).isEqualTo("embedded-order-1");
            assertThat(record.value().status()).isEqualTo(InventoryReservationStatus.RESERVED);
            assertThat(record.value().correlationId()).isEqualTo("embedded-correlation-1");
        }
    }

    private Consumer<String, InventoryReservationResultEvent> resultConsumer() {
        Map<String, Object> props = KafkaTestUtils.consumerProps("inventory-result-test", "false", embeddedKafka);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "com.example.inventory.model");
        props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, InventoryReservationResultEvent.class.getName());
        props.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        return new org.springframework.kafka.core.DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                new JsonDeserializer<>(InventoryReservationResultEvent.class, false)
        ).createConsumer();
    }
}
