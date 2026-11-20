INSERT INTO products(sku,name,price,quantity)
SELECT 'PEN-001','Ручка',2.50,100 WHERE NOT EXISTS(SELECT 1 FROM products WHERE sku='PEN-001');
INSERT INTO products(sku,name,price,quantity)
SELECT 'BOOK-001','Блокнот',7.90,20 WHERE NOT EXISTS(SELECT 1 FROM products WHERE sku='BOOK-001');
