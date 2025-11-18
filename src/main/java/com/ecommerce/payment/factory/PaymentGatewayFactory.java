package com.ecommerce.payment.factory;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.payment.model.PaymentMethod;
import com.ecommerce.payment.service.PaymentGateway;
import com.ecommerce.payment.service.impl.CreditCardPaymentGateway;
import com.ecommerce.payment.service.impl.DebitCardPaymentGateway;
import com.ecommerce.payment.service.impl.UpiPaymentGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Factory Pattern implementation for Payment Gateways
 * Follows Open/Closed Principle - open for extension, closed for modification
 */
@Component
@RequiredArgsConstructor
public class PaymentGatewayFactory {

    private final CreditCardPaymentGateway creditCardGateway;
    private final DebitCardPaymentGateway debitCardGateway;
    private final UpiPaymentGateway upiGateway;

    public PaymentGateway getPaymentGateway(PaymentMethod method) {
        return switch (method) {
            case CREDIT_CARD -> creditCardGateway;
            case DEBIT_CARD -> debitCardGateway;
            case UPI -> upiGateway;
            default -> throw new BusinessException("Payment method not supported: " + method);
        };
    }
}