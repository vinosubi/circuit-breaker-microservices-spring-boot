package com.vino.orderservice.service;

import com.vino.orderservice.dto.InventoryResponse;
import com.vino.orderservice.dto.OrderRequest;
import com.vino.orderservice.entity.OrderEntity;
import com.vino.orderservice.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private WebClient.Builder webClientBuilder;

    @CircuitBreaker(name = "inventoryCb", fallbackMethod = "inventoryFallback")
    public String placeOrder(OrderRequest request) {
        // Call Inventory service with WebClient and Circuit Breaker
        Mono<InventoryResponse> inventoryResponseMono = webClientBuilder.build()
                .get()
                .uri("http://localhost:8082/inventory/" + request.getProductId())
                .retrieve()
                .bodyToMono(InventoryResponse.class);

        InventoryResponse inventory = inventoryResponseMono.block();  // Block for simplicity (sync call)

        if (inventory != null && inventory.getStock() >= request.getQuantity()) {
            // Deduct stock (call PUT to update inventory)
            webClientBuilder.build()
                    .put()
                    .uri("http://localhost:8082/inventory/" + request.getProductId() + "?deduct=" + request.getQuantity())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            // Save order
            OrderEntity order = new OrderEntity();
            order.setProductId(request.getProductId());
            order.setQuantity(request.getQuantity());
            orderRepository.save(order);

            return "Order placed successfully";
        } else {
            return "Insufficient stock";
        }
    }

    // New: Specific fallback for when circuit is OPEN (fast reject)
    public String inventoryFallback(OrderRequest request, CallNotPermittedException ex) {
        return "Inventory service is down (Circuit Breaker OPEN - fast reject). Please try later.";
    }

    // Existing: For normal failures (attempted calls that failed)
    public String inventoryFallback(OrderRequest request, Throwable throwable) {
        return "Inventory service unavailable (attempt failed). Please try later.";
    }
}