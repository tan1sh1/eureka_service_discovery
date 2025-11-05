package com.hdfclife.orderservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private DiscoveryClient discoveryClient;

    private List<Map<String, Object>> orders = new ArrayList<>();

    @PostMapping
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> orderRequest) {


        System.out.println("🔍 Looking up payment-service instances...");
        List<ServiceInstance> instances = discoveryClient.getInstances("payment-service");
        System.out.println("Found instances: " + instances);

        if (instances.isEmpty()) {
            throw new RuntimeException(" Payment service not available!");
        }

        String paymentUrl = instances.get(0).getUri() + "/payments/" + orderRequest.getOrDefault("orderId", 1);

        Map<String, Object> paymentResponse = WebClient.create()
                .get()
                .uri(paymentUrl)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        Map<String, Object> newOrder = new HashMap<>();
        newOrder.put("orderId", orderRequest.getOrDefault("orderId", orders.size() + 1));
        newOrder.put("productName", orderRequest.getOrDefault("productName", "Laptop"));
        newOrder.put("paymentDetails", paymentResponse);

        orders.add(newOrder);
        return newOrder;
    }

    @GetMapping
    public List<Map<String, Object>> getAllOrders() {
        return orders;
    }
}