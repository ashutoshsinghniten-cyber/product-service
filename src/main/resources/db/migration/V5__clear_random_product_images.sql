-- V4 backfilled every product with a random, name-unrelated stock photo.
-- Clear it so the frontend can pick a real photo based on the product's name instead.
UPDATE products SET image_url = NULL;
