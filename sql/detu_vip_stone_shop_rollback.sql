-- DETU-01 rollback: bỏ listing Đá mài của task và khôi phục mọi dòng bị trùng ID trước snapshot.
-- Giữ bảng detu_vip_stone_backup_* đến khi hoàn tất kiểm tra sau restart.

START TRANSACTION;

DELETE FROM item_shop
WHERE `id` = 909 AND `tab_id` = 58 AND `temp_id` = 1439
  AND `cost` = 1000 AND `icon_spec` = 4028;

DELETE FROM tab_shop
WHERE `id` = 58 AND `shop_id` = 31 AND `NAME` = 'Nguyên liệu'
  AND NOT EXISTS (SELECT 1 FROM item_shop WHERE `tab_id` = 58);

INSERT IGNORE INTO tab_shop (`id`, `shop_id`, `NAME`)
SELECT `id`, `shop_id`, `NAME`
FROM detu_vip_stone_backup_tab_20261216
WHERE `id` <> -20261216;

INSERT IGNORE INTO item_shop
    (`id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`)
SELECT `id`, `tab_id`, `temp_id`, `is_new`, `is_sell`, `type_sell`, `cost`, `icon_spec`, `create_time`
FROM detu_vip_stone_backup_item_20261216
WHERE `id` <> -20261216;

COMMIT;
