USE account_book_demo;
SELECT b.book_id, b.book_name, COUNT(e.entry_id) AS entries,
       SUM(CASE WHEN e.entry_type='INCOME' THEN e.amount ELSE 0 END) AS income,
       SUM(CASE WHEN e.entry_type='EXPENSE' THEN e.amount ELSE 0 END) AS expense,
       b.initial_capital + COALESCE(SUM(CASE WHEN e.entry_type='INCOME'
          THEN e.amount ELSE -e.amount END),0) AS balance
FROM account_book b LEFT JOIN book_entry e ON e.book_id=b.book_id
GROUP BY b.book_id, b.book_name, b.initial_capital ORDER BY b.book_id;

-- 查询到 12:00 这一整分钟，包含午餐 12:00:35。
SELECT book_id,entry_id,category,amount,created_at FROM book_entry
WHERE book_id=1 AND created_at >= '2026-12-23 08:00:00'
AND created_at < '2026-12-23 12:01:00' ORDER BY entry_id;
