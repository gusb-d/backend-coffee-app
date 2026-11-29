-- 1. Audit columns (who created / last updated each row) on existing tables
ALTER TABLE users
    ADD COLUMN created_by UUID,
    ADD COLUMN updated_by UUID;

ALTER TABLE user_identities
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ADD COLUMN created_by UUID,
    ADD COLUMN updated_by UUID;

-- 2. The previous detailed "brew methods" table becomes the user's own equipment.
--    brew_methods is reused below (V6) for the universal catalog.
ALTER TABLE brew_methods RENAME TO brewing_equipment;
ALTER TABLE brewing_equipment RENAME CONSTRAINT brew_methods_pkey TO brewing_equipment_pkey;
ALTER TABLE brewing_equipment RENAME CONSTRAINT ck_brew_methods_status TO ck_brewing_equipment_status;
ALTER TABLE brewing_equipment RENAME CONSTRAINT ck_brew_methods_price TO ck_brewing_equipment_price;
ALTER TABLE brewing_equipment RENAME CONSTRAINT ck_brew_methods_currency TO ck_brewing_equipment_currency;
ALTER INDEX idx_brew_methods_name RENAME TO idx_brewing_equipment_name;
ALTER INDEX idx_brew_methods_status RENAME TO idx_brewing_equipment_status;

-- Equipment now belongs to a user: the ownerless sample row from V4 is removed
DELETE FROM brewing_equipment;

ALTER TABLE brewing_equipment
    ADD COLUMN user_id    UUID NOT NULL,
    ADD COLUMN created_by UUID,
    ADD COLUMN updated_by UUID,
    ADD CONSTRAINT fk_brewing_equipment_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;

CREATE INDEX idx_brewing_equipment_user ON brewing_equipment (user_id, name);
