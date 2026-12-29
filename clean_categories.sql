SET FOREIGN_KEY_CHECKS = 0;

-- Move all products to the General category
UPDATE bricks.products SET category_id = 1, category = 'General';

-- Delete all other categories
DELETE FROM bricks.categories WHERE id != 1;

SET FOREIGN_KEY_CHECKS = 1;
