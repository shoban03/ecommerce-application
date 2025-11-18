package com.ecommerce.payment.service.impl;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.model.PaymentStatus;
import com.ecommerce.payment.service.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Slf4j
public class CreditCardPaymentGateway implements PaymentGateway {

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing credit card payment for order: {}", request.getOrderId());

        // Simulate payment processing
        String transactionId = "CC-" + UUID.randomUUID().toString();

        return PaymentResponse.builder()
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.COMPLETED)
                .transactionId(transactionId)
                .paymentDetails("Credit Card payment processed successfully")
                .build();
    }

    @Override
    public boolean verifyPayment(String transactionId) {
        log.info("Verifying credit card payment: {}", transactionId);
        return transactionId != null && transactionId.startsWith("CC-");
    }

    @Override
    public PaymentResponse refundPayment(String transactionId, BigDecimal amount) {
        log.info("Refunding credit card payment: {}", transactionId);

        return PaymentResponse.builder()
                .transactionId(transactionId)
                .amount(amount)
                .status(PaymentStatus.REFUNDED)
                .paymentDetails("Refund processed successfully")
                .build();
    }

    @Override
    public String getGatewayName() {
        return "CreditCardGateway";
    }
}