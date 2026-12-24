USE account_book_demo;
-- 一次性演示数据。只有空库才导入，重复执行不再追加。
START TRANSACTION;
SET @seed = NOT EXISTS (SELECT 1 FROM account_book);
INSERT INTO account_book (book_name,initial_capital,next_entry_id)
SELECT '生活账本',1000.00,5 WHERE @seed;
SET @life = LAST_INSERT_ID();
INSERT INTO book_entry (book_id,entry_id,category,entry_type,amount,note,created_at)
SELECT @life,1,'早餐','EXPENSE',8.50,'食堂豆浆','2026-12-23 08:00:00' WHERE @seed
UNION ALL SELECT @life,2,'午餐','EXPENSE',15.80,'','2026-12-23 12:00:35' WHERE @seed
UNION ALL SELECT @life,3,'晚餐','EXPENSE',21.90,'','2026-12-23 18:00:00' WHERE @seed
UNION ALL SELECT @life,4,'兼职收入','INCOME',120.00,'','2026-12-23 20:00:00' WHERE @seed;
INSERT INTO account_book (book_name,initial_capital,next_entry_id)
SELECT '学习账本',500.00,2 WHERE @seed;
INSERT INTO book_entry (book_id,entry_id,category,entry_type,amount)
SELECT LAST_INSERT_ID(),1,'教材费','EXPENSE',59.90 WHERE @seed;
COMMIT;
