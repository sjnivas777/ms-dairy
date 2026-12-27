-- ============================================================
-- MS DAIRY - Sample Data
-- ============================================================

USE ms_dairy_db;

-- Roles
INSERT INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_CUSTOMER')
  ON DUPLICATE KEY UPDATE name = name;

-- Admin user (password: Admin@123)
INSERT INTO users (full_name, email, phone, password, address, role_id, blocked)
SELECT 'MS Dairy Admin', 'admin@msdairy.com', '9999999999',
       '$2b$12$5JqLd5zOQP./nuI4k8QNCOcV4GJxpoHkRCTp.bsB1Cb0cuvqnSdSi',
       'MS Dairy Head Office', r.id, 0
FROM roles r WHERE r.name = 'ROLE_ADMIN'
ON DUPLICATE KEY UPDATE email = email;

-- Customer user (password: Customer@123)
INSERT INTO users (full_name, email, phone, password, address, role_id, blocked)
SELECT 'Test Customer', 'customer@msdairy.com', '9888888888',
       '$2b$12$2jlNj6eYany2Nive8Ltqsu3m0xxWHVVIR.J91GqZ42y/NBdADOaIW',
       '12, Green Street, Dairy Town', r.id, 0
FROM roles r WHERE r.name = 'ROLE_CUSTOMER'
ON DUPLICATE KEY UPDATE email = email;

-- Categories
INSERT INTO categories (name, slug, description, image_url) VALUES
 ('Fresh Milk','fresh-milk','Pure and fresh cow milk delivered daily.','/uploads/categories/fresh-milk.png'),
 ('Curd','curd','Thick and creamy curd made from fresh milk.','/uploads/categories/curd.png'),
 ('Butter','butter','Salted and unsalted farm butter.','/uploads/categories/butter.png'),
 ('Ghee','ghee','Pure clarified butter (ghee) for cooking.','/uploads/categories/ghee.png'),
 ('Paneer','paneer','Soft, fresh cottage cheese.','/uploads/categories/paneer.png'),
 ('Cheese','cheese','A variety of natural cheese.','/uploads/categories/cheese.png'),
 ('Buttermilk','buttermilk','Refreshing spiced buttermilk.','/uploads/categories/buttermilk.png'),
 ('Milk Sweets','milk-sweets','Traditional sweets made from pure milk.','/uploads/categories/milk-sweets.png'),
 ('Other Dairy Products','other-dairy','Other dairy essentials.','/uploads/categories/other.png')
ON DUPLICATE KEY UPDATE name = name;

-- Payment settings (single row)
INSERT INTO payment_settings (id, upi_id, qr_image_url, instructions, cod_enabled)
VALUES (1, 'msdairy@upi', '/uploads/qr/upi-qr.png',
        'Scan the QR code using any UPI app, pay the exact amount, then upload the payment screenshot for verification.', 1)
ON DUPLICATE KEY UPDATE upi_id = upi_id;

-- Products (image paths are placeholders; replace with uploaded images)
INSERT INTO products (name, description, category_id, quantity, weight, price, discount_price, stock, status, featured, image_url) VALUES
 ('Fresh Full Cream Milk','Pure farm-fresh full cream milk, rich in calcium and protein.', (SELECT id FROM categories WHERE slug='fresh-milk'), '1 Litre','1 L', 60.00, 55.00, 100, 'ACTIVE', 1, '/uploads/products/fresh-milk.jpg'),
 ('Toned Milk','Light and healthy toned milk for everyday use.', (SELECT id FROM categories WHERE slug='fresh-milk'), '1 Litre','1 L', 50.00, 48.00, 120, 'ACTIVE', 1, '/uploads/products/toned-milk.jpg'),
 ('Fresh Curd','Thick, creamy curd made from pure milk.', (SELECT id FROM categories WHERE slug='curd'), '500 g','500 g', 45.00, 40.00, 80, 'ACTIVE', 1, '/uploads/products/curd.jpg'),
 ('Salted Butter','Creamy salted butter for cooking and baking.', (SELECT id FROM categories WHERE slug='butter'), '100 g','100 g', 55.00, NULL, 60, 'ACTIVE', 1, '/uploads/products/butter.jpg'),
 ('Pure Cow Ghee','Aromatic pure cow ghee for traditional cooking.', (SELECT id FROM categories WHERE slug='ghee'), '500 ml','500 ml', 420.00, 399.00, 40, 'ACTIVE', 1, '/uploads/products/ghee.jpg'),
 ('Fresh Paneer','Soft and fresh cottage cheese.', (SELECT id FROM categories WHERE slug='paneer'), '200 g','200 g', 90.00, 85.00, 50, 'ACTIVE', 1, '/uploads/products/paneer.jpg'),
 ('Cheddar Cheese','Aged cheddar cheese block.', (SELECT id FROM categories WHERE slug='cheese'), '200 g','200 g', 180.00, 165.00, 35, 'ACTIVE', 0, '/uploads/products/cheese.jpg'),
 ('Spiced Buttermilk','Refreshing spiced buttermilk drink.', (SELECT id FROM categories WHERE slug='buttermilk'), '200 ml','200 ml', 25.00, NULL, 90, 'ACTIVE', 0, '/uploads/products/buttermilk.jpg'),
 ('Milk Cake','Traditional milk cake sweet.', (SELECT id FROM categories WHERE slug='milk-sweets'), '250 g','250 g', 150.00, 135.00, 30, 'ACTIVE', 1, '/uploads/products/milk-cake.jpg'),
 ('Rasgulla (Pack)','Soft rasgulla in sugar syrup.', (SELECT id FROM categories WHERE slug='milk-sweets'), '500 g','500 g', 220.00, 200.00, 25, 'ACTIVE', 0, '/uploads/products/rasgulla.jpg');

-- Sample reviews
INSERT INTO reviews (user_id, product_id, rating, comment)
SELECT u.id, p.id, 5, 'Excellent quality and fresh delivery!'
FROM users u, products p
WHERE u.email = 'customer@msdairy.com' AND p.name = 'Fresh Full Cream Milk'
LIMIT 1;
