-- Create users table
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       name VARCHAR(100) NOT NULL,
                       phone VARCHAR(20),
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create addresses table
CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,
                           user_id BIGINT NOT NULL,
                           street VARCHAR(200) NOT NULL,
                           city VARCHAR(100) NOT NULL,
                           state VARCHAR(100) NOT NULL,
                           country VARCHAR(100) NOT NULL,
                           postal_code VARCHAR(20) NOT NULL,
                           is_default BOOLEAN NOT NULL DEFAULT FALSE,
                           CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes for better query performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_phone ON users(phone);
CREATE INDEX idx_address_user_id ON addresses(user_id);
CREATE INDEX idx_address_is_default ON addresses(user_id, is_default);

-- Add comments for documentation
COMMENT ON TABLE users IS 'Stores user account information';
COMMENT ON TABLE addresses IS 'Stores user delivery addresses';

COMMENT ON COLUMN users.email IS 'Unique email address for user login';
COMMENT ON COLUMN users.phone IS 'Contact phone number';
COMMENT ON COLUMN addresses.is_default IS 'Flag indicating if this is the default delivery address';