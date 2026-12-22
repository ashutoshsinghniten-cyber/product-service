-- Cart moved out into its own cart-service (own database). Remove it from product_db.
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
