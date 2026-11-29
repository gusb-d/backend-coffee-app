-- Brewing equipment catalog (V60, AeroPress, Chemex...). Independent table: no foreign keys yet.
CREATE TABLE brew_methods
(
    id                          UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    name                        VARCHAR(100) NOT NULL,
    brand                       VARCHAR(100),
    model                       VARCHAR(100),
    price                       NUMERIC(12, 2),
    currency                    VARCHAR(3)   NOT NULL DEFAULT 'MXN',
    status                      VARCHAR(30)  NOT NULL DEFAULT 'IN_USE',
    purchase_origin             VARCHAR(150),

    -- Files are stored outside the database; only their metadata lives here
    image_file_key              VARCHAR(255),
    image_content_type          VARCHAR(100),
    image_file_name             VARCHAR(255),
    image_size_bytes            BIGINT,

    invoice_file_key            VARCHAR(255),
    invoice_content_type        VARCHAR(100),
    invoice_file_name           VARCHAR(255),
    invoice_size_bytes          BIGINT,

    purchase_photo_file_key     VARCHAR(255),
    purchase_photo_content_type VARCHAR(100),
    purchase_photo_file_name    VARCHAR(255),
    purchase_photo_size_bytes   BIGINT,

    created_at                  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT ck_brew_methods_status CHECK (status IN ('IN_USE', 'STORED', 'DAMAGED', 'SOLD', 'GIVEN_AWAY')),
    CONSTRAINT ck_brew_methods_price CHECK (price IS NULL OR price >= 0),
    CONSTRAINT ck_brew_methods_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX idx_brew_methods_name ON brew_methods (LOWER(name));
CREATE INDEX idx_brew_methods_status ON brew_methods (status);
