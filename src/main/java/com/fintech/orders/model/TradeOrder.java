// Folder location of this file inside src/main/java
package com.fintech.orders.model;

// Exact decimal type for money (never use double/float for prices)
import java.math.BigDecimal;

// 'record' = shortcut Java class that auto-generates constructor, getters, and toString()
// Fields go inside ( ) separated by commas, NOT semicolons
public record TradeOrder(
        String orderId,    // Unique trade ID, e.g., "ORD-1001"
        String ticker,     // Stock symbol, e.g., "AAPL"
        String side,       // Direction: "BUY" or "SELL"
        int quantity,      // Number of shares
        BigDecimal price,  // Exact price per share
        String status      // Lifecycle state: "NEW", "FILLED", "REJECTED"
) {} // Empty body — Java generates all the boilerplate behind the scenes
