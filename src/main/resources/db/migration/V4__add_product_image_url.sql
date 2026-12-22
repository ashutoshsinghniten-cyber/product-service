ALTER TABLE products ADD COLUMN image_url VARCHAR(500) NULL;

UPDATE products SET image_url = CONCAT('https://picsum.photos/seed/', id, '/400') WHERE image_url IS NULL;
