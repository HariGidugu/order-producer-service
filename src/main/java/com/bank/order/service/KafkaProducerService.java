package com.bank.order.service;

import com.bank.order.dto.OrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.order-events}")
    private String topicName;

    /**
     * Publishes an order event to the configured Kafka topic.
     *
     * @param order the order request DTO containing the details
     */
    public void sendOrderEvent(OrderRequest order) {
        String key = order.getOrderId();
        
        log.info("Attempting to send order event to topic [{}]: key={}, value={}", topicName, key, order);

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topicName, key, order);

        // Add callback to handle success and failure for observability
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published order event: key={}, partition={}, offset={}",
                        key,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish order event: key={}, error={}", key, ex.getMessage(), ex);
                // Note: Depending on rules, you might want to throw a custom exception,
                // store to a DLQ (Dead Letter Queue) DB table, or retry manually.
                // Spring Kafka retries on transient errors automatically.
            }
        });
    }
}
