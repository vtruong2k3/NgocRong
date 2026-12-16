-- SHOP-01: nâng option Shop VIP Santa, thêm mẫu đã có và cập nhật Giáp cấp 4.
-- Bảng backup giữ nguyên option gốc trước khi migration sửa dữ liệu.

CREATE TABLE IF NOT EXISTS shop_vip_backup_options_20261216 LIKE item_shop_option;

INSERT IGNORE INTO shop_vip_backup_options_20261216 (`id`, `item_shop_id`, `option_id`, `param`)
SELECT `id`, `item_shop_id`, `option_id`, `param`
FROM item_shop_option
WHERE `item_shop_id` BETWEEN 836 AND 886
  AND `id` BETWEEN 1400 AND 1701;

START TRANSACTION;

INSERT INTO item_shop (`id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`) VALUES
(890, 52, 883, 1, 1, 1, 300, 4028, CURRENT_TIMESTAMP),
(891, 52, 884, 1, 1, 1, 300, 4028, CURRENT_TIMESTAMP),
(892, 52, 885, 1, 1, 1, 300, 4028, CURRENT_TIMESTAMP),
(893, 53, 1515, 1, 1, 1, 100, 4028, CURRENT_TIMESTAMP),
(894, 53, 1519, 1, 1, 1, 100, 4028, CURRENT_TIMESTAMP),
(895, 53, 1571, 1, 1, 1, 100, 4028, CURRENT_TIMESTAMP),
(896, 53, 1694, 1, 1, 1, 100, 4028, CURRENT_TIMESTAMP),
(897, 53, 1706, 1, 1, 1, 100, 4028, CURRENT_TIMESTAMP),
(898, 54, 1443, 1, 1, 1, 50, 4028, CURRENT_TIMESTAMP),
(899, 54, 1487, 1, 1, 1, 50, 4028, CURRENT_TIMESTAMP),
(900, 54, 1677, 1, 1, 1, 50, 4028, CURRENT_TIMESTAMP),
(901, 54, 1678, 1, 1, 1, 50, 4028, CURRENT_TIMESTAMP),
(902, 55, 1629, 1, 1, 1, 150, 4028, CURRENT_TIMESTAMP),
(903, 55, 1630, 1, 1, 1, 150, 4028, CURRENT_TIMESTAMP),
(904, 55, 1682, 1, 1, 1, 150, 4028, CURRENT_TIMESTAMP),
(905, 55, 1686, 1, 1, 1, 150, 4028, CURRENT_TIMESTAMP),
(906, 55, 1712, 1, 1, 1, 150, 4028, CURRENT_TIMESTAMP),
(907, 55, 1729, 1, 1, 1, 150, 4028, CURRENT_TIMESTAMP),
(908, 52, 1454, 1, 1, 0, 10000000, 4028, CURRENT_TIMESTAMP)
ON DUPLICATE KEY UPDATE
  `tab_id` = VALUES(`tab_id`),
  `temp_id` = VALUES(`temp_id`),
  `is_new` = VALUES(`is_new`),
  `is_sell` = VALUES(`is_sell`),
  `type_sell` = VALUES(`type_sell`),
  `cost` = VALUES(`cost`),
  `icon_spec` = VALUES(`icon_spec`);

DELETE FROM item_shop_option
WHERE `item_shop_id` BETWEEN 836 AND 886
   OR `item_shop_id` BETWEEN 890 AND 908;

INSERT INTO item_shop_option (`item_shop_id`, `option_id`, `param`)
SELECT i.id, 50, 35 + MOD(i.id, 3) * 5
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id, 77, 30
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id, 103, 30
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id, 95, 4 + MOD(i.id, 3)
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id, 5, 20 + MOD(i.id, 3) * 5
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id, 106, 1
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id,
       CASE MOD(i.id, 9)
         WHEN 0 THEN 14 WHEN 1 THEN 16 WHEN 2 THEN 94
         WHEN 3 THEN 98 WHEN 4 THEN 99 WHEN 5 THEN 101
         WHEN 6 THEN 108 WHEN 7 THEN 116 ELSE 162
       END,
       CASE MOD(i.id, 9)
         WHEN 0 THEN 4 WHEN 1 THEN 12 WHEN 2 THEN 5
         WHEN 3 THEN 8 WHEN 4 THEN 8 WHEN 5 THEN 15
         WHEN 6 THEN 5 WHEN 7 THEN 1 ELSE 3
       END
FROM item_shop i WHERE i.tab_id = 52 AND i.is_sell = 1
UNION ALL
SELECT i.id, 50, 8 + MOD(i.id, 5)
FROM item_shop i WHERE i.tab_id = 53 AND i.is_sell = 1
UNION ALL
SELECT i.id, 77, 15
FROM item_shop i WHERE i.tab_id = 53 AND i.is_sell = 1
UNION ALL
SELECT i.id, 103, 15
FROM item_shop i WHERE i.tab_id = 53 AND i.is_sell = 1
UNION ALL
SELECT i.id,
       CASE MOD(i.id, 9)
         WHEN 0 THEN 5 WHEN 1 THEN 16 WHEN 2 THEN 94
         WHEN 3 THEN 98 WHEN 4 THEN 99 WHEN 5 THEN 100
         WHEN 6 THEN 101 WHEN 7 THEN 108 ELSE 162
       END,
       CASE MOD(i.id, 9)
         WHEN 0 THEN 15 WHEN 1 THEN 10 WHEN 2 THEN 5
         WHEN 3 THEN 8 WHEN 4 THEN 8 WHEN 5 THEN 20
         WHEN 6 THEN 20 WHEN 7 THEN 5 ELSE 3
       END
FROM item_shop i WHERE i.tab_id = 53 AND i.is_sell = 1
UNION ALL
SELECT i.id, 95, 3
FROM item_shop i
WHERE i.tab_id = 53 AND i.is_sell = 1 AND i.id IN (850, 860, 867, 868, 893, 897)
UNION ALL
SELECT i.id, 50, 5 + MOD(i.id, 4)
FROM item_shop i WHERE i.tab_id = 54 AND i.is_sell = 1
UNION ALL
SELECT i.id, 77, 10
FROM item_shop i WHERE i.tab_id = 54 AND i.is_sell = 1
UNION ALL
SELECT i.id, 103, 10
FROM item_shop i WHERE i.tab_id = 54 AND i.is_sell = 1
UNION ALL
SELECT i.id, 16, 10 + MOD(i.id, 6)
FROM item_shop i WHERE i.tab_id = 54 AND i.is_sell = 1
UNION ALL
SELECT i.id,
       CASE MOD(i.id, 3) WHEN 0 THEN 94 WHEN 1 THEN 101 ELSE 108 END,
       CASE MOD(i.id, 3) WHEN 0 THEN 5 WHEN 1 THEN 15 ELSE 5 END
FROM item_shop i WHERE i.tab_id = 54 AND i.is_sell = 1
UNION ALL
SELECT i.id, 50, 10 + MOD(i.id, 6)
FROM item_shop i WHERE i.tab_id = 55 AND i.is_sell = 1
UNION ALL
SELECT i.id, 77, 15
FROM item_shop i WHERE i.tab_id = 55 AND i.is_sell = 1
UNION ALL
SELECT i.id, 103, 15
FROM item_shop i WHERE i.tab_id = 55 AND i.is_sell = 1
UNION ALL
SELECT i.id, 95, 3 + MOD(i.id, 3)
FROM item_shop i WHERE i.tab_id = 55 AND i.is_sell = 1
UNION ALL
SELECT i.id,
       CASE MOD(i.id, 7)
         WHEN 0 THEN 5 WHEN 1 THEN 94 WHEN 2 THEN 99
         WHEN 3 THEN 100 WHEN 4 THEN 101 WHEN 5 THEN 108 ELSE 162
       END,
       CASE MOD(i.id, 7)
         WHEN 0 THEN 15 WHEN 1 THEN 5 WHEN 2 THEN 5
         WHEN 3 THEN 15 WHEN 4 THEN 15 WHEN 5 THEN 5 ELSE 3
       END
FROM item_shop i WHERE i.tab_id = 55 AND i.is_sell = 1;

-- Giáp tập luyện cấp 4 giữ option 9 làm bộ đếm thời gian.
INSERT INTO item_shop_option (`item_shop_id`, `option_id`, `param`) VALUES
(886, 9, 0),
(886, 50, 25),
(886, 77, 30),
(886, 103, 30),
(886, 101, 15);

-- Cải trang Super Black Goku Rose: 10.000.000 vật phẩm [457] Thỏi vàng qua iconSpec 4028; mọi chỉ số số học >= 60.
DELETE FROM item_shop_option WHERE `item_shop_id` = 908;
INSERT INTO item_shop_option (`item_shop_id`, `option_id`, `param`) VALUES
(908, 50, 100),
(908, 77, 100),
(908, 103, 100),
(908, 95, 60),
(908, 96, 60),
(908, 5, 100),
(908, 14, 60),
(908, 16, 60),
(908, 94, 60),
(908, 98, 60),
(908, 99, 60),
(908, 100, 60),
(908, 101, 100),
(908, 106, 1),
(908, 108, 60),
(908, 116, 1),
(908, 162, 60);

-- Bù đủ hút HP (95), tốc độ chạy (16) và giáp (94) cho từng nhóm.
INSERT INTO item_shop_option (`item_shop_id`, `option_id`, `param`)
SELECT i.id, 95,
       CASE i.tab_id WHEN 53 THEN 2 WHEN 54 THEN 2 WHEN 56 THEN 2 ELSE 3 END
FROM item_shop i
WHERE i.tab_id BETWEEN 52 AND 56 AND i.is_sell = 1
  AND NOT EXISTS (SELECT 1 FROM item_shop_option o WHERE o.item_shop_id = i.id AND o.option_id = 95);

INSERT INTO item_shop_option (`item_shop_id`, `option_id`, `param`)
SELECT i.id, 16,
       CASE i.tab_id WHEN 52 THEN 10 WHEN 53 THEN 10 WHEN 55 THEN 8 WHEN 56 THEN 15 ELSE 10 END
FROM item_shop i
WHERE i.tab_id BETWEEN 52 AND 56 AND i.is_sell = 1
  AND NOT EXISTS (SELECT 1 FROM item_shop_option o WHERE o.item_shop_id = i.id AND o.option_id = 16);

INSERT INTO item_shop_option (`item_shop_id`, `option_id`, `param`)
SELECT i.id, 94,
       CASE i.tab_id WHEN 52 THEN 5 WHEN 53 THEN 5 WHEN 54 THEN 3 WHEN 55 THEN 3 WHEN 56 THEN 10 ELSE 5 END
FROM item_shop i
WHERE i.tab_id BETWEEN 52 AND 56 AND i.is_sell = 1
  AND NOT EXISTS (SELECT 1 FROM item_shop_option o WHERE o.item_shop_id = i.id AND o.option_id = 94);

COMMIT;
