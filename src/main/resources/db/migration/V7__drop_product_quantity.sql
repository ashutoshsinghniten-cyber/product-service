-- Stock is no longer tracked in product-service's own database - it is now
-- fetched live from an external stock-service via API.
ALTER TABLE products DROP COLUMN quantity;
