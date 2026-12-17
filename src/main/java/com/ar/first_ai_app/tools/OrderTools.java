package com.ar.first_ai_app.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {

    @Tool(description = "Get the current delivery status and expected delivery date of an order using its orderId")
    public String getOrderStatus(@ToolParam(description = "The unique order ID, for example ORD-101 or ORD-102") String orderId){

        return switch (orderId.toUpperCase()){
            case "ORD-101" -> "Order ORD-101 is Shipped via BlueDart. Expected delivery: Tomorrow by 6:00 PM.";
            case "ORD-102" -> "Order ORD-102 is Delivered on 14th December.";
            case "ORD-103" -> "Order ORD-103 is Cancelled due to payment failure.";
            default -> "No order found with ID: " + orderId;
        };
    }
}
