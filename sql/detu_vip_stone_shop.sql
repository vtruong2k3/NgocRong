-- DETU-01: bán Đá mài [1439] ở Shop VIP của Santa bằng Thỏi vàng [457].
-- Hậu kiểm: item_shop 909/tab 58/temp 1439/cost 1000/icon 4028; tab 58 thuộc shop 31.
-- Các bảng backup giữ dữ liệu trùng ID trước lần chạy đầu để hỗ trợ rollback an toàn.

CREATE TABLE IF NOT EXISTS detu_vip_stone_backup_tab_20261216 LIKE tab_shop;
CREATE TABLE IF NOT EXISTS detu_vip_stone_backup_item_20261216 LIKE item_shop;

INSERT IGNORE INTO detu_vip_stone_backup_tab_20261216 (`id`, `shop_id`, `NAME`)
SELECT `id`, `shop_id`, `NAME`
FROM tab_shop
WHERE (`id` = 58 OR (`shop_id` = 31 AND `NAME` = 'Nguyên liệu'))
  AND NOT EXISTS (
      SELECT 1 FROM detu_vip_stone_backup_tab_20261216 WHERE `id` = -20261216
  );
INSERT IGNORE INTO detu_vip_stone_backup_tab_20261216 (`id`, `shop_id`, `NAME`)
VALUES (-20261216, 0, '__SNAPSHOT_MARKER__');

INSERT IGNORE INTO detu_vip_stone_backup_item_20261216
    (`id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`)
SELECT `id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`
FROM item_shop
WHERE (`id` = 909 OR (`tab_id` = 58 AND `temp_id` = 1439))
  AND NOT EXISTS (
      SELECT 1 FROM detu_vip_stone_backup_item_20261216 WHERE `id` = -20261216
  );
INSERT IGNORE INTO detu_vip_stone_backup_item_20261216
    (`id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`)
VALUES (-20261216, 0, 0, 0, 0, 0, 0, 0, NULL);

START TRANSACTION;

INSERT INTO tab_shop (`id`, `shop_id`, `NAME`)
SELECT 58, 31, 'Nguyên liệu'
WHERE NOT EXISTS (SELECT 1 FROM tab_shop WHERE `id` = 58)
  AND NOT EXISTS (SELECT 1 FROM tab_shop WHERE `shop_id` = 31 AND `NAME` = 'Nguyên liệu');

INSERT INTO item_shop
    (`id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`)
SELECT 909, 58, 1439, 1, 1, 1, 1000, 4028, CURRENT_TIMESTAMP
WHERE EXISTS (
        SELECT 1 FROM tab_shop WHERE `id` = 58 AND `shop_id` = 31 AND `NAME` = 'Nguyên liệu'
    )
  AND NOT EXISTS (SELECT 1 FROM item_shop WHERE `id` = 909)
  AND NOT EXISTS (SELECT 1 FROM item_shop WHERE `tab_id` = 58 AND `temp_id` = 1439);

COMMIT;

-- Kết quả phải có đúng một tab nguyên liệu và một listing bán 1 viên với giá 1000 Thỏi vàng.
SELECT t.`id` AS `tab_id`, t.`shop_id`, t.`NAME`, i.`id` AS `item_shop_id`,
       i.`temp_id`, i.`is_sell`, i.`cost`, i.`icon_spec`
FROM tab_shop t
LEFT JOIN item_shop i ON i.`tab_id` = t.`id` AND i.`temp_id` = 1439
WHERE t.`id` = 58 AND t.`shop_id` = 31;
