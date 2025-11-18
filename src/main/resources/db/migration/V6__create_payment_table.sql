-- Create payments table
CREATE TABLE payments (
                          id BIGSERIAL PRIMARY KEY,
                          order_id BIGINT NOT NULL UNIQUE,
                          amount DECIMAL(10, 2) NOT NULL,
                          payment_method VARCHAR(20) NOT NULL,
                          status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                          transaction_id VARCHAR(100) UNIQUE,
                          payment_details VARCHAR(500),
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          completed_at TIMESTAMP,
                          CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT,
                          CONSTRAINT chk_payment_amount_positive CHECK (amount > 0)
);

-- Create indexes
CREATE UNIQUE INDEX idx_payment_order ON payments(order_id);
CREATE UNIQUE INDEX idx_payment_transaction ON payments(transaction_id);
CREATE INDEX idx_payment_status ON payments(status);
CREATE INDEX idx_payment_method ON payments(payment_method);

-- Comments
COMMENT ON TABLE payments IS 'Payment transactions for orders';
COMMENT ON COLUMN payments.transaction_id IS 'Unique transaction ID from payment gateway';
COMMENT ON COLUMN payments.payment_method IS 'Payment method used (CREDIT_CARD, DEBIT_CARD, UPI, etc.)';
COMMENT ON COLUMN payments.completed_at IS 'Timestamp when payment was completed';