package com.example.Customer_Support_Reply_Assistant.dto;

public record SupportResponse(
        String reply,
        String model,
        Integer inputTokens,
        Integer outputTokens,
        String finishReason
) {

}
