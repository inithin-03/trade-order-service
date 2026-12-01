// Declares the package (folder) where this REST controller lives.
package com.fintech.orders.controller;

// Imports our TradeOrder data model used for incoming JSON requests and outgoing JSON responses.
import com.fintech.orders.model.TradeOrder;

// Imports the OrderService class so Spring can inject it into this controller via Dependency Injection.
import com.fintech.orders.service.OrderService;

// Imports Spring's HttpStatus enum, which gives readable names like HttpStatus.CREATED (201) instead of raw numbers.
import org.springframework.http.HttpStatus;

// Imports ResponseEntity, which lets us customize the full HTTP response (status code + headers + body).
import org.springframework.http.ResponseEntity;

// Imports @GetMapping to route HTTP GET requests (reading data) to a Java method.
import org.springframework.web.bind.annotation.GetMapping;

// Imports @PostMapping to route HTTP POST requests (creating new data) to a Java method.
import org.springframework.web.bind.annotation.PostMapping;

// Imports @RequestBody, which tells Jackson to convert incoming JSON text into a Java TradeOrder object.
import org.springframework.web.bind.annotation.RequestBody;

// Imports @RequestMapping to define the shared base URL prefix for all endpoints inside this class.
import org.springframework.web.bind.annotation.RequestMapping;

// Imports @RestController (combines @Controller + @ResponseBody) so return values auto-convert to JSON.
import org.springframework.web.bind.annotation.RestController;

// Imports the List interface for returning a JSON array of TradeOrder records.
import java.util.List;

/**
 * HTTP entry point for the Trade Order API.
 * Stays thin by delegating all business rules and storage to OrderService.
 */
@RestController // Marks this class as a web API controller managed by Spring and serializes responses to JSON.
@RequestMapping("/api/v1/orders") // Maps every endpoint in this class under the base path /api/v1/orders.
public class OrderController {

    // Holds the reference to our injected OrderService Bean.
    // 'final' enforces immutability: once Spring injects it in the constructor, it can never be changed or null.
    private final OrderService orderService;

    /**
     * Constructor Dependency Injection.
     * Spring automatically locates the @Service OrderService Bean at startup and passes it here.
     * We never write 'new OrderService()' anywhere in this class.
     *
     * @param orderService the Spring-managed OrderService Bean
     */
    public OrderController(OrderService orderService) {
        // Assigns the Spring-injected OrderService Bean to our final field for all endpoint methods to use.
        this.orderService = orderService;
    }

    /**
     * Handles HTTP GET /api/v1/orders.
     * Returns HTTP 200 OK by default along with all stored orders serialized as a JSON array.
     *
     * @return list of all TradeOrder records
     */
    @GetMapping // Routes incoming HTTP GET requests on /api/v1/orders to this method.
    public List<TradeOrder> getAllOrders() {
        // Delegates the work to the injected OrderService instead of touching storage directly.
        return orderService.getAllOrders();
    }

    /**
     * Handles HTTP POST /api/v1/orders.
     * Validates and creates a new trade order, returning an explicit HTTP status code.
     *
     * @param order incoming JSON payload automatically converted into a TradeOrder by @RequestBody
     * @return ResponseEntity with HTTP 201 + saved TradeOrder on success, or HTTP 400 + error text on failure
     */
    @PostMapping // Routes incoming HTTP POST requests on /api/v1/orders to this method.
    public ResponseEntity<?> createOrder(@RequestBody TradeOrder order) {
        try {
            // Calls the injected OrderService to run FinTech validations and save the trade.
            TradeOrder savedOrder = orderService.createOrder(order);

            // Builds a full HTTP response with status 201 Created and the saved TradeOrder as the JSON body.
            return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
        } catch (IllegalArgumentException ex) {
            // Catches validation errors thrown by OrderService and returns HTTP 400 Bad Request + the exact reason.
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
