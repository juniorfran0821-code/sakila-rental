CREATE TABLE IF NOT EXISTS app_role (
    role_id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS app_user (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    role_id INT NOT NULL,
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES app_role(role_id)
);

INSERT INTO app_role (name) VALUES ('ADMIN'), ('USER');

ALTER TABLE rental ALTER COLUMN staff_id DROP NOT NULL;
ALTER TABLE inventory ALTER COLUMN store_id DROP NOT NULL;
ALTER TABLE film ALTER COLUMN release_year TYPE INTEGER USING release_year::INTEGER;
ALTER TABLE rental DROP CONSTRAINT IF EXISTS rental_customer_id_fkey;

CREATE UNIQUE INDEX IF NOT EXISTS idx_one_active_rental_per_inventory
ON rental (inventory_id)
WHERE return_date IS NULL;