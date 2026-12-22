-- Reverting V7: stock goes back to being tracked locally in product-service's own database
-- instead of being fetched from an external stock-service.
ALTER TABLE products ADD COLUMN quantity INT NOT NULL DEFAULT 0;
