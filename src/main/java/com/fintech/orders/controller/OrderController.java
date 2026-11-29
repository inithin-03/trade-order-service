// Folder location of this file (must be under com.fintech.orders so Spring scans it)
package com.fintech.orders.controller;

// Imports our TradeOrder record so this class can use it
import com.fintech.orders.model.TradeOrder;
// Imports Spring Web annotations (@RestController, @GetMapping, @PostMapping, etc.)
import org.springframework.web.bind.annotation.*;

// Standard Java utilities for prices and lists
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Tells Spring: "Create a Bean of this class, accept HTTP requests, and return JSON (not HTML)"
@RestController
// Base URL for every method inside this class: http://localhost:8080/api/v1/orders
@RequestMapping("/api/v1/orders")
public class OrderController {
    // Temporary in-memory "database" holding 2 sample orders
    // Wrapped in new ArrayList<>(...) because List.of(...) alone is read-only and blocks .add()
    private final List<TradeOrder> orders = new ArrayList<>(List.of(
            new TradeOrder("ORD-1001", "AAPL", "BUY", 100, new BigDecimal("228.50"), "FILLED"),
            new TradeOrder("ORD-1002", "MSFT", "SELL", 50, new BigDecimal("415.00"), "NEW")
    ));

    // Catches HTTP GET requests to /api/v1/orders (Client wants to READ orders)
    @GetMapping
    public List<TradeOrder> getAllOrders() {
        // Returns a normal Java List -> Jackson automatically converts it into a JSON array
        return orders;
    }

    // Catches HTTP POST requests to /api/v1/orders (Client wants to CREATE a new order)
    @PostMapping
    // @RequestBody tells Jackson: "Read incoming JSON from the request and turn it into a TradeOrder"
    public TradeOrder createOrder(@RequestBody TradeOrder order) {
        orders.add(order); // Save the new order into our in-memory list
        return order;      // Send the saved order back as JSON confirmation
    }
}
