package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;

import java.math.BigDecimal;

/**
 * Payment Gateway interface following Strategy Pattern
 * Allows different payment implementations
 */
public interface PaymentGateway {

    /**
     * Process payment through specific gateway
     */
    PaymentResponse processPayment(PaymentRequest request);

    /**
     * Verify payment status
     */
    boolean verifyPayment(String transactionId);

    /**
     * Refund payment
     */
    PaymentResponse refundPayment(String transactionId, BigDecimal amount);

    /**
     * Get gateway name
     */
    String getGatewayName();
}