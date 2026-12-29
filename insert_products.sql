SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE bricks.orders;
TRUNCATE TABLE bricks.products;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO bricks.products (name, category_id, category, description, price, discount, stock, image, status) VALUES 
('Red Clay Bricks', 1, 'General', 'High-quality red clay bricks for durable construction.', 10.00, 0.00, 1000, 'bricks.png', 'active'),
('Portland Cement Bag', 11, 'cement', 'Premium 50kg bag of Portland cement.', 450.00, 5.00, 500, 'cement.png', 'active'),
('TMT Steel Rods', 10, 'steel', 'High-grade TMT steel rebars for reinforcement.', 6000.00, 100.00, 200, 'steel.png', 'active'),
('Galvanized Iron Sheets', 1, 'General', 'Corrugated iron sheets for strong roofing.', 850.00, 10.00, 300, 'iron_sheets.png', 'active'),
('Interlocking Zigzag Bricks', 3, 'zig zag brick', 'Durable interlocking paving bricks for outdoor use.', 15.00, 0.00, 5000, 'zigzag_bricks.png', 'active'),
('Solid Cement Blocks', 2, 'cement bricks', 'Strong and solid concrete cement blocks.', 45.00, 2.00, 2000, 'cement_bricks.png', 'active'),
('Heavy Transport Service', 1, 'General', 'Reliable dump truck transport service for materials.', 1500.00, 0.00, 10, 'transport.png', 'active'),
('Manufactured Sand (M-Sand)', 1, 'General', 'High-quality M-Sand for strong concrete mixture.', 3500.00, 50.00, 100, 'msand.png', 'active'),
('Construction Gravel', 1, 'General', 'Coarse aggregate stones for foundation and concrete.', 2500.00, 0.00, 150, 'gravel.png', 'active'),
('Portable Concrete Mixer', 1, 'General', 'Heavy duty portable concrete mixer machine rental.', 1200.00, 0.00, 5, 'concrete_mixer.png', 'active');
