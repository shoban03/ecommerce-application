-- Create orders table
CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        order_number VARCHAR(50) NOT NULL UNIQUE,
                        user_id BIGINT NOT NULL,
                        status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                        total_amount DECIMAL(10, 2) NOT NULL,
                        shipping_address_id BIGINT NOT NULL,
                        notes VARCHAR(1000),
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
                        CONSTRAINT fk_orders_address FOREIGN KEY (shipping_address_id) REFERENCES addresses(id) ON DELETE RESTRICT,
                        CONSTRAINT chk_total_positive CHECK (total_amount > 0)
);

-- Create order_items table
CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL,
                             product_id BIGINT NOT NULL,
                             quantity INTEGER NOT NULL,
                             price DECIMAL(10, 2) NOT NULL,
                             product_name VARCHAR(100),
                             product_sku VARCHAR(100),
                             CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                             CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
                             CONSTRAINT chk_order_quantity_positive CHECK (quantity > 0),
                             CONSTRAINT chk_order_price_positive CHECK (price > 0)
);

-- Create indexes
CREATE UNIQUE INDEX idx_order_number ON orders(order_number);
CREATE INDEX idx_order_user ON orders(user_id);
CREATE INDEX idx_order_status ON orders(status);
CREATE INDEX idx_order_created ON orders(created_at);
CREATE INDEX idx_order_item_order ON order_items(order_id);
CREATE INDEX idx_order_item_product ON order_items(product_id);

-- Comments
COMMENT ON TABLE orders IS 'Customer orders';
COMMENT ON TABLE order_items IS 'Items in orders';
COMMENT ON COLUMN orders.order_number IS 'Unique order identifier for tracking';
COMMENT ON COLUMN order_items.product_name IS 'Snapshot of product name at time of order';
COMMENT ON COLUMN order_items.product_sku IS 'Snapshot of product SKU at time of order';