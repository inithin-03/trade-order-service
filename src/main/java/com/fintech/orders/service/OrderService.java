// Declares the package (folder) where this class lives.
// Because it is under com.fintech.orders, Spring Boot automatically discovers it during startup scanning.
package com.fintech.orders.service;

// Imports our immutable TradeOrder record so this service can store, validate, and return TradeOrder objects.
import com.fintech.orders.model.TradeOrder;

// Imports Spring's @Service annotation, which registers this class as a business-logic Bean in Spring's container.
import org.springframework.stereotype.Service;

// Imports BigDecimal for exact decimal math (required in FinTech because double/float cause rounding errors).
import java.math.BigDecimal;

// Imports ArrayList, a resizable list implementation that lets us add new orders at runtime.
import java.util.ArrayList;

// Imports the List interface, the standard Java contract for ordered collections of items.
import java.util.List;

/**
 * Service layer responsible for trade order business rules and temporary in-memory storage.
 * Keeping rules here ensures every entry point (REST, Kafka, FIX) enforces identical validations.
 */
@Service // Instructs Spring to create and manage ONE shared instance (Bean) of OrderService at startup.
public class OrderService {

    // In-memory list acting as a temporary database until we connect PostgreSQL/Oracle later.
    // 'private' hides the raw list from other classes; 'final' prevents the list reference from being reassigned.
    // Wrapped in new ArrayList<>(...) because List.of(...) alone is read-only and throws an error on .add().
    private final List<TradeOrder> orders = new ArrayList<>(List.of(
            // Seed Order #1: uses String constructor for BigDecimal so 228.50 stays exact with zero binary drift.
            new TradeOrder("ORD-1001", "AAPL", "BUY", 100, new BigDecimal("228.50"), "FILLED"),
            // Seed Order #2: provides initial sample data so GET /api/v1/orders returns data immediately.
            new TradeOrder("ORD-1002", "MSFT", "SELL", 50, new BigDecimal("415.00"), "NEW")
    ));

    /**
     * Fetches all stored trade orders.
     *
     * @return the full list of TradeOrder records currently held in memory
     */
    public List<TradeOrder> getAllOrders() {
        // Returns the list of orders back to whichever caller (such as OrderController) requested it.
        return orders;
    }

    /**
     * Enforces FinTech trade validation rules and stores valid orders.
     *
     * @param order the incoming TradeOrder received from the caller
     * @return the saved TradeOrder once all validations pass
     * @throws IllegalArgumentException if quantity, price, or side violates business rules
     */
    public TradeOrder createOrder(TradeOrder order) {

        // Rule 1: Reject zero or negative share quantities.
        // Java records generate accessor methods matching the field name (.quantity() instead of .getQuantity()).
        if (order.quantity() <= 0) {
            // Immediately aborts saving and throws an exception that OrderController turns into HTTP 400.
            throw new IllegalArgumentException("Order quantity must be greater than 0");
        }

        // Rule 2: Reject missing (null), zero, or negative prices.
        // compareTo(BigDecimal.ZERO) returns -1 if negative, 0 if zero, or 1 if positive,
        // and safely ignores decimal scale differences (treating 0 and 0.00 as equal).
        if (order.price() == null || order.price().compareTo(BigDecimal.ZERO) <= 0) {
            // Immediately aborts saving and sends a clear rejection reason back to the caller.
            throw new IllegalArgumentException("Order price must be greater than 0");
        }

        // Rule 3: Ensure the trade side is present and is either BUY or SELL.
        // equalsIgnoreCase() accepts "BUY", "buy", "Sell", etc., avoiding case-sensitivity bugs.
        if (order.side() == null ||
                (!order.side().equalsIgnoreCase("BUY") && !order.side().equalsIgnoreCase("SELL"))) {
            // Immediately aborts saving if an invalid trade direction (e.g., "HOLD") was sent.
            throw new IllegalArgumentException("Order side must be BUY or SELL");
        }

        // All FinTech business rules passed — append the new order to our in-memory list.
        orders.add(order);

        // Return the saved TradeOrder so OrderController can include it in the HTTP 201 response body.
        return order;
    }
}
