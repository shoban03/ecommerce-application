package com.ecommerce.payment.service.impl;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.factory.PaymentGatewayFactory;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.model.Payment;
import com.ecommerce.payment.model.PaymentStatus;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.payment.service.PaymentGateway;
import com.ecommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayFactory paymentGatewayFactory;
    private final PaymentMapper paymentMapper;

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment for order ID: {}", request.getOrderId());

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));

        if (paymentRepository.existsByOrderId(request.getOrderId())) {
            throw new BusinessException("Payment already exists for this order");
        }

        if (!order.getTotalAmount().equals(request.getAmount())) {
            throw new BusinessException("Payment amount does not match order total");
        }

        // Get appropriate payment gateway using Factory Pattern
        PaymentGateway gateway = paymentGatewayFactory.getPaymentGateway(request.getPaymentMethod());

        // Process payment through gateway
        PaymentResponse gatewayResponse = gateway.processPayment(request);

        // Save payment record
        Payment payment = Payment.builder()
                .order(order)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(gatewayResponse.getStatus())
                .transactionId(gatewayResponse.getTransactionId())
                .paymentDetails(gatewayResponse.getPaymentDetails())
                .build();

        if (gatewayResponse.getStatus() == PaymentStatus.COMPLETED) {
            payment.markAsCompleted(gatewayResponse.getTransactionId());
        }

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment processed successfully with transaction ID: {}", savedPayment.getTransactionId());

        return paymentMapper.toResponse(savedPayment);
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        log.debug("Fetching payment with ID: {}", id);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        log.debug("Fetching payment for order ID: {}", orderId);

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "orderId", orderId));

        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse getPaymentByTransactionId(String transactionId) {
        log.debug("Fetching payment with transaction ID: {}", transactionId);

        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", transactionId));

        return paymentMapper.toResponse(payment);
    }

    @Override
    public List<PaymentResponse> getPaymentsByStatus(PaymentStatus status) {
        log.debug("Fetching payments with status: {}", status);

        List<Payment> payments = paymentRepository.findByStatus(status);
        return paymentMapper.toResponseList(payments);
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long id, BigDecimal amount) {
        log.info("Refunding payment ID: {}, amount: {}", id, amount);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new BusinessException("Can only refund completed payments");
        }

        if (amount.compareTo(payment.getAmount()) > 0) {
            throw new BusinessException("Refund amount cannot exceed payment amount");
        }

        PaymentGateway gateway = paymentGatewayFactory.getPaymentGateway(payment.getPaymentMethod());
        gateway.refundPayment(payment.getTransactionId(), amount);

        payment.markAsRefunded();
        Payment refundedPayment = paymentRepository.save(payment);

        log.info("Payment refunded successfully");
        return paymentMapper.toResponse(refundedPayment);
    }

    @Override
    public boolean verifyPayment(String transactionId) {
        log.debug("Verifying payment with transaction ID: {}", transactionId);

        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "transactionId", transactionId));

        PaymentGateway gateway = paymentGatewayFactory.getPaymentGateway(payment.getPaymentMethod());
        return gateway.verifyPayment(transactionId);
    }
}