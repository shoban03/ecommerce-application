-- Create categories table
CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL UNIQUE,
                            description VARCHAR(500),
                            parent_id BIGINT,
                            active BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_categories_parent FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE CASCADE
);

-- Create products table
CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(200) NOT NULL,
                          description VARCHAR(2000),
                          price DECIMAL(10, 2) NOT NULL,
                          category_id BIGINT NOT NULL,
                          brand VARCHAR(100),
                          sku VARCHAR(100) UNIQUE,
                          active BOOLEAN NOT NULL DEFAULT TRUE,
                          featured BOOLEAN NOT NULL DEFAULT FALSE,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
                          CONSTRAINT chk_price_positive CHECK (price > 0)
);

-- Create product_images table
CREATE TABLE product_images (
                                id BIGSERIAL PRIMARY KEY,
                                product_id BIGINT NOT NULL,
                                image_url VARCHAR(500) NOT NULL,
                                alt_text VARCHAR(100),
                                is_primary BOOLEAN NOT NULL DEFAULT FALSE,
                                display_order INTEGER NOT NULL DEFAULT 0,
                                CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Create indexes for better query performance
CREATE INDEX idx_category_name ON categories(name);
CREATE INDEX idx_category_parent ON categories(parent_id);
CREATE INDEX idx_category_active ON categories(active);

CREATE INDEX idx_product_name ON products(name);
CREATE INDEX idx_product_category ON products(category_id);
CREATE INDEX idx_product_price ON products(price);
CREATE INDEX idx_product_brand ON products(brand);
CREATE INDEX idx_product_sku ON products(sku);
CREATE INDEX idx_product_active ON products(active);
CREATE INDEX idx_product_featured ON products(featured);

CREATE INDEX idx_product_image_product ON product_images(product_id);
CREATE INDEX idx_product_image_primary ON product_images(product_id, is_primary);

-- Add comments for documentation
COMMENT ON TABLE categories IS 'Product categories with hierarchical structure';
COMMENT ON TABLE products IS 'Product catalog';
COMMENT ON TABLE product_images IS 'Product image URLs';

COMMENT ON COLUMN categories.parent_id IS 'Parent category ID for hierarchical structure';
COMMENT ON COLUMN products.price IS 'Product price in base currency';
COMMENT ON COLUMN products.sku IS 'Stock Keeping Unit - unique product identifier';
COMMENT ON COLUMN products.featured IS 'Flag for featured/highlighted products';
COMMENT ON COLUMN product_images.is_primary IS 'Flag indicating primary product image';
COMMENT ON COLUMN product_images.display_order IS 'Order for displaying images';

-- Insert sample categories
INSERT INTO categories (name, description, active) VALUES
                                                       ('Electronics', 'Electronic devices and gadgets', TRUE),
                                                       ('Clothing', 'Apparel and fashion', TRUE),
                                                       ('Books', 'Books and publications', TRUE),
                                                       ('Home & Kitchen', 'Home and kitchen appliances', TRUE),
                                                       ('Sports', 'Sports equipment and accessories', TRUE);

-- Insert sample sub-categories
INSERT INTO categories (name, description, parent_id, active)
SELECT 'Smartphones', 'Mobile phones and smartphones', id, TRUE
FROM categories WHERE name = 'Electronics';

INSERT INTO categories (name, description, parent_id, active)
SELECT 'Laptops', 'Laptop computers', id, TRUE
FROM categories WHERE name = 'Electronics';

INSERT INTO categories (name, description, parent_id, active)
SELECT 'Mens Clothing', 'Clothing for men', id, TRUE
FROM categories WHERE name = 'Clothing';

INSERT INTO categories (name, description, parent_id, active)
SELECT 'Womens Clothing', 'Clothing for women', id, TRUE
FROM categories WHERE name = 'Clothing';