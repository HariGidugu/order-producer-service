package com.bank.order.service;

import com.bank.order.dto.OrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final KafkaProducerService kafkaProducerService;

    /**
     * Processes the incoming order request.
     * Delegating the persistence or publishing logic out of controller.
     *
     * @param orderRequest the validated order request
     */
    public void processOrder(OrderRequest orderRequest) {
        log.info("Processing order for customer: {}", orderRequest.getCustomerId());
        
        // Business logic or data enrichment could go here
        
        // Publish order to Kafka
        kafkaProducerService.sendOrderEvent(orderRequest);
    }
}
