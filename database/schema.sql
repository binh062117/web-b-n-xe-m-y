IF DB_ID('MotoSalesDB') IS NULL
BEGIN
    CREATE DATABASE MotoSalesDB;
END;
GO

USE MotoSalesDB;
GO

CREATE TABLE roles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(30) NOT NULL UNIQUE,
    description NVARCHAR(255) NULL
);

CREATE TABLE users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(120) NOT NULL,
    email NVARCHAR(160) NOT NULL UNIQUE,
    password_hash NVARCHAR(255) NOT NULL,
    google_id NVARCHAR(120) NULL,
    email_verified BIT NOT NULL DEFAULT 0,
    role NVARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
);

CREATE INDEX ix_users_email ON users(email);
CREATE INDEX ix_users_role ON users(role);
CREATE UNIQUE INDEX ux_users_google_id ON users(google_id) WHERE google_id IS NOT NULL;

CREATE TABLE user_tokens (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    token NVARCHAR(120) NOT NULL UNIQUE,
    token_type NVARCHAR(30) NOT NULL,
    expires_at DATETIME2 NOT NULL,
    used_at DATETIME2 NULL,
    CONSTRAINT fk_user_tokens_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE brands (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(120) NOT NULL UNIQUE,
    country NVARCHAR(80) NULL,
    is_active BIT NOT NULL DEFAULT 1
);

CREATE TABLE motorcycles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    brand_id INT NOT NULL,
    model_name NVARCHAR(160) NOT NULL,
    engine_capacity NVARCHAR(40) NULL,
    color NVARCHAR(80) NULL,
    price DECIMAL(18,2) NOT NULL,
    stock_quantity INT NOT NULL DEFAULT 0,
    description NVARCHAR(MAX) NULL,
    image_url NVARCHAR(500) NULL,
    image_base64 NVARCHAR(MAX) NULL,
    image_content_type NVARCHAR(80) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_motorcycles_brands FOREIGN KEY (brand_id) REFERENCES brands(id),
    CONSTRAINT ck_motorcycles_price CHECK (price >= 0),
    CONSTRAINT ck_motorcycles_stock CHECK (stock_quantity >= 0)
);

CREATE INDEX ix_motorcycles_brand ON motorcycles(brand_id);
CREATE INDEX ix_motorcycles_active_created ON motorcycles(is_active, created_at DESC);
CREATE INDEX ix_motorcycles_price ON motorcycles(price);

CREATE TABLE showrooms (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(160) NOT NULL,
    address NVARCHAR(255) NOT NULL,
    phone NVARCHAR(30) NULL,
    is_active BIT NOT NULL DEFAULT 1
);

CREATE TABLE vouchers (
    id INT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(40) NOT NULL UNIQUE,
    discount_percent INT NOT NULL DEFAULT 0,
    is_active BIT NOT NULL DEFAULT 1,
    expires_at DATETIME2 NULL
);

CREATE TABLE carts (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_carts_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE cart_items (
    id INT IDENTITY(1,1) PRIMARY KEY,
    cart_id INT NOT NULL,
    motorcycle_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_cart_items_carts FOREIGN KEY (cart_id) REFERENCES carts(id),
    CONSTRAINT fk_cart_items_motorcycles FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id),
    CONSTRAINT ck_cart_items_quantity CHECK (quantity > 0),
    CONSTRAINT uq_cart_items UNIQUE (cart_id, motorcycle_id)
);

CREATE TABLE orders (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_status NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_provider NVARCHAR(30) NOT NULL DEFAULT 'COD',
    appointment_date DATETIME2 NULL,
    showroom_address NVARCHAR(255) NULL,
    note NVARCHAR(500) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_orders_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX ix_orders_user_created ON orders(user_id, created_at DESC);
CREATE INDEX ix_orders_status ON orders(status);

CREATE TABLE order_items (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    motorcycle_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(18,2) NOT NULL,
    CONSTRAINT fk_order_items_orders FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_items_motorcycles FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id),
    CONSTRAINT ck_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT ck_order_items_price CHECK (unit_price >= 0)
);

CREATE TABLE payments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    provider NVARCHAR(30) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
    transaction_ref NVARCHAR(80) NULL,
    bank_code NVARCHAR(30) NULL,
    response_code NVARCHAR(20) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_payments_orders FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE INDEX ix_payments_order ON payments(order_id);

CREATE TABLE reviews (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    motorcycle_id INT NOT NULL,
    rating INT NOT NULL,
    comment NVARCHAR(500) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_reviews_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_reviews_motorcycles FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id)
);

CREATE TABLE contact_messages (
    id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(120) NOT NULL,
    email NVARCHAR(160) NOT NULL,
    message NVARCHAR(1000) NOT NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'NEW',
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
);

CREATE TABLE notifications (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    title NVARCHAR(160) NOT NULL,
    content NVARCHAR(500) NOT NULL,
    is_read BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_notifications_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE shipments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    showroom_id INT NOT NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    scheduled_at DATETIME2 NULL,
    delivered_at DATETIME2 NULL,
    receiver_name NVARCHAR(120) NULL,
    receiver_phone NVARCHAR(30) NULL,
    CONSTRAINT fk_shipments_orders FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_shipments_showrooms FOREIGN KEY (showroom_id) REFERENCES showrooms(id)
);

CREATE TABLE blog_posts (
    id INT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(180) NOT NULL,
    slug NVARCHAR(200) NOT NULL UNIQUE,
    content NVARCHAR(MAX) NOT NULL,
    author_id INT NOT NULL,
    is_published BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_blog_posts_users FOREIGN KEY (author_id) REFERENCES users(id)
);

CREATE TABLE wishlists (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    motorcycle_id INT NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_wishlists_users FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_wishlists_motorcycles FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id),
    CONSTRAINT uq_wishlists UNIQUE (user_id, motorcycle_id)
);

CREATE TABLE audit_logs (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NULL,
    action NVARCHAR(120) NOT NULL,
    entity_name NVARCHAR(80) NULL,
    entity_id INT NULL,
    ip_address NVARCHAR(60) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
    CONSTRAINT fk_audit_logs_users FOREIGN KEY (user_id) REFERENCES users(id)
);
