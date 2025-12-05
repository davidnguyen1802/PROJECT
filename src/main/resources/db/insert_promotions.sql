-- ============================================================
-- INSERT PROMOTIONS DATA FROM promotion.txt
-- Total: 11 records
-- Note: discount_type in txt file uses 'AMOUNT' but database ENUM is 'PERCENT','AMOUNT'
-- ============================================================

USE hotels_management;

-- Disable foreign key checks temporarily for faster insertion
SET FOREIGN_KEY_CHECKS = 0;

-- Insert promotions data
INSERT INTO promotion (id, code, name, description, discount_value, discount_type, min_purchase_limit, max_discount_amount, start_date, remaining_days, end_date, usage_limit, times_used, id_status, created_at, updated_at, version) VALUES
(1, 'SAVE10', 'Giảm 10%', 'Mã giảm 10%', 10.00, 'PERCENT', 0.00, 200000.00, '2025-10-01 00:00:00', 60, '2025-11-30 00:00:00', -1, 0, 1, '2025-10-01 09:30:16', '2025-11-05 08:53:38', 0),
(2, 'WELCOME5', 'Giảm 50k', 'Khách mới giảm 50k', 50000.00, 'AMOUNT', 0.00, 50000.00, '2025-10-01 00:00:00', 90, '2025-12-30 00:00:00', -1, 0, 1, '2025-10-01 09:30:16', '2025-10-01 09:30:16', 0),
(3, 'OCT15', 'Tháng 10 -15%', 'Áp dụng cuối tuần', 15.00, 'PERCENT', 500000.00, 300000.00, '2025-10-01 00:00:00', 31, '2025-11-01 00:00:00', 100, 0, 1, '2025-10-01 09:30:16', '2025-11-05 08:53:38', 0),
(4, 'WEEKEND8', 'Giảm 80k', 'Cuối tuần', 80000.00, 'AMOUNT', 400000.00, 80000.00, '2025-10-01 00:00:00', 45, '2025-11-15 00:00:00', 500, 0, 1, '2025-10-01 09:30:16', '2025-10-01 09:30:16', 0),
(5, 'LONGSTAY12', '12%', 'Ở >=3 đêm', 12.00, 'PERCENT', 1000000.00, 600000.00, '2025-10-01 00:00:00', 120, '2026-01-29 00:00:00', 200, 0, 1, '2025-10-01 09:30:16', '2025-11-05 08:53:38', 0),
(6, 'HONEY200', 'Giảm 200k', 'Cặp đôi', 200000.00, 'AMOUNT', 800000.00, 200000.00, '2025-10-01 00:00:00', 120, '2026-01-29 00:00:00', 300, 0, 1, '2025-10-01 09:30:16', '2025-10-01 09:30:16', 0),
(7, 'VIP20', '20%', 'Khách thân thiết', 20.00, 'PERCENT', 2000000.00, 800000.00, '2025-10-01 00:00:00', 180, '2026-03-30 00:00:00', 100, 0, 1, '2025-10-01 09:30:16', '2025-11-05 08:53:38', 0),
(8, 'FLASH9', '9%', 'Flash sale', 9.00, 'PERCENT', 0.00, 300000.00, '2025-10-05 00:00:00', 15, '2025-10-20 00:00:00', 1000, 0, 1, '2025-10-01 09:30:16', '2025-11-05 08:53:38', 0),
(9, 'BIRTHDAY25', '25%', 'Sinh nhật', 25.00, 'PERCENT', 500000.00, 700000.00, '2025-10-01 00:00:00', 60, '2025-11-30 00:00:00', 300, 0, 1, '2025-10-01 09:30:16', '2025-11-05 08:53:38', 0),
(10, 'HALONG100', '100k', 'Chỉ Hạ Long', 100000.00, 'AMOUNT', 600000.00, 100000.00, '2025-10-01 00:00:00', 60, '2025-11-30 00:00:00', 200, 0, 1, '2025-10-01 09:30:16', '2025-10-01 09:30:16', 0),
(11, 'FLAT1000', 'Giảm 1.000đ', 'Giảm cố định 1.000đ cho đơn đủ điều kiện', 1000.00, 'AMOUNT', 0.00, 1000.00, '2025-11-07 03:06:28', 30, '2025-12-07 03:06:28', -1, 0, 1, '2025-11-07 03:06:28', '2025-11-13 15:15:01', 2);

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- Display success message
SELECT 'Promotions data inserted successfully! Total records: 11' AS Result;

-- Show inserted promotions summary
SELECT
    code,
    name,
    discount_value,
    discount_type,
    usage_limit,
    CASE
        WHEN end_date < NOW() THEN 'EXPIRED'
        WHEN start_date > NOW() THEN 'NOT STARTED'
        ELSE 'ACTIVE'
    END AS current_status
FROM promotion
ORDER BY id;
