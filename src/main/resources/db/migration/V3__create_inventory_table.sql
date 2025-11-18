-- Create inventory table
CREATE TABLE inventory (
                           id BIGSERIAL PRIMARY KEY,
                           product_id BIGINT NOT NULL UNIQUE,
                           quantity INTEGER NOT NULL DEFAULT 0,
                           reserved_quantity INTEGER NOT NULL DEFAULT 0,
                           low_stock_threshold INTEGER NOT NULL DEFAULT 10,
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
                           CONSTRAINT chk_quantity_non_negative CHECK (quantity >= 0),
                           CONSTRAINT chk_reserved_non_negative CHECK (reserved_quantity >= 0),
                           CONSTRAINT chk_reserved_not_exceed CHECK (reserved_quantity <= quantity),
                           CONSTRAINT chk_threshold_positive CHECK (low_stock_threshold > 0)
);

-- Create indexes for better query performance
CREATE UNIQUE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_low_stock ON inventory((quantity - reserved_quantity), low_stock_threshold);

-- Add comments
COMMENT ON TABLE inventory IS 'Product inventory and stock management';
COMMENT ON COLUMN inventory.quantity IS 'Total quantity in stock';
COMMENT ON COLUMN inventory.reserved_quantity IS 'Quantity reserved for pending orders';
COMMENT ON COLUMN inventory.low_stock_threshold IS 'Threshold for low stock alerts';

-- Insert sample inventory for existing products
INSERT INTO inventory (product_id, quantity, reserved_quantity, low_stock_threshold)
SELECT id, 100, 0, 10 FROM products WHERE active = TRUE
ON CONFLICT (product_id) DO NOTHING;