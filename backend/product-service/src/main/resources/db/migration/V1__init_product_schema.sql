CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE categories (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(150) NOT NULL,
    slug            VARCHAR(180) NOT NULL UNIQUE,
    description     TEXT,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE products (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title               VARCHAR(255) NOT NULL,
    slug                VARCHAR(280) NOT NULL UNIQUE,
    short_description   VARCHAR(500),
    description         TEXT,
    brand               VARCHAR(120),
    category_id         UUID NOT NULL REFERENCES categories (id),
    price               NUMERIC(12, 2) NOT NULL,
    discount_price      NUMERIC(12, 2),
    stock_quantity      INTEGER NOT NULL DEFAULT 0,
    sku                 VARCHAR(80) NOT NULL UNIQUE,
    rating              NUMERIC(3, 2) NOT NULL DEFAULT 0.00,
    total_reviews       INTEGER NOT NULL DEFAULT 0,
    thumbnail           VARCHAR(500),
    featured            BOOLEAN NOT NULL DEFAULT FALSE,
    trending            BOOLEAN NOT NULL DEFAULT FALSE,
    best_seller         BOOLEAN NOT NULL DEFAULT FALSE,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_products_price CHECK (price >= 0),
    CONSTRAINT chk_products_discount CHECK (discount_price IS NULL OR discount_price >= 0),
    CONSTRAINT chk_products_stock CHECK (stock_quantity >= 0),
    CONSTRAINT chk_products_rating CHECK (rating >= 0 AND rating <= 5)
);

CREATE TABLE product_images (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id      UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    url             VARCHAR(500) NOT NULL,
    alt_text        VARCHAR(255),
    sort_order      INTEGER NOT NULL DEFAULT 0,
    is_primary      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product_variants (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id      UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    sku             VARCHAR(80) NOT NULL,
    name            VARCHAR(150) NOT NULL,
    attributes      JSONB,
    price           NUMERIC(12, 2),
    discount_price  NUMERIC(12, 2),
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (product_id, sku)
);

CREATE TABLE product_inventory (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id          UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    variant_id          UUID REFERENCES product_variants (id) ON DELETE CASCADE,
    quantity_available  INTEGER NOT NULL DEFAULT 0,
    quantity_reserved   INTEGER NOT NULL DEFAULT 0,
    warehouse_sku       VARCHAR(80),
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_inventory_available CHECK (quantity_available >= 0),
    CONSTRAINT chk_inventory_reserved CHECK (quantity_reserved >= 0)
);

CREATE INDEX idx_products_category_id ON products (category_id);
CREATE INDEX idx_products_slug ON products (slug);
CREATE INDEX idx_products_active ON products (active);
CREATE INDEX idx_products_featured ON products (featured) WHERE featured = TRUE;
CREATE INDEX idx_products_trending ON products (trending) WHERE trending = TRUE;
CREATE INDEX idx_products_best_seller ON products (best_seller) WHERE best_seller = TRUE;
CREATE INDEX idx_products_price ON products (price);
CREATE INDEX idx_products_rating ON products (rating);
CREATE INDEX idx_products_brand ON products (brand);
CREATE INDEX idx_products_title_lower ON products (LOWER(title));
CREATE INDEX idx_product_images_product_id ON product_images (product_id);
CREATE INDEX idx_product_variants_product_id ON product_variants (product_id);
CREATE INDEX idx_product_inventory_product_id ON product_inventory (product_id);
CREATE INDEX idx_product_inventory_variant_id ON product_inventory (variant_id);
CREATE INDEX idx_categories_slug ON categories (slug);
