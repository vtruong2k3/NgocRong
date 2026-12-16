-- SHOP-01 rollback. Restores the 189 original option rows captured before the extension.
-- Keep shop_vip_backup_options_20261216 until the rollback is no longer needed.

START TRANSACTION;

DELETE FROM item_shop_option
WHERE `item_shop_id` BETWEEN 836 AND 886
   OR `item_shop_id` BETWEEN 890 AND 908;

DELETE FROM item_shop
WHERE `id` BETWEEN 890 AND 908
  AND `tab_id` BETWEEN 52 AND 55;

INSERT INTO item_shop_option (`id`, `item_shop_id`, `option_id`, `param`)
SELECT `id`, `item_shop_id`, `option_id`, `param`
FROM shop_vip_backup_options_20261216;

COMMIT;
