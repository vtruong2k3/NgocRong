-- DETU-01 rollback: chỉ xóa hàng map farm do task tạo, giữ nguyên map/asset 164 cũ.

START TRANSACTION;

DELETE FROM map_template
WHERE `id` = 185
  AND `NAME` = 'Mỏ Đá'
  AND `type` = 0
  AND `tile_id` = 31
  AND `bg_id` = 18
  AND `npcs` IN ('[[39,300,168]]', '[[39,120,192]]');

-- Dọn hàng farm ID 164 do bản migration cũ tạo; hàng map 164 tên khác được giữ nguyên.
DELETE FROM map_template
WHERE `id` = 164
  AND `NAME` = 'Mỏ Đá Mài'
  AND `type` = 0
  AND `tile_id` = 31
  AND `bg_id` = 18
  AND `npcs` = '[[39,72,192]]';

COMMIT;

-- Hậu kiểm sau rollback: không còn hàng farm Mỏ Đá ở ID185 hoặc hàng cũ do task tạo ở ID164.
SELECT `id`, `NAME`
FROM map_template
WHERE `id` IN (164, 185)
  AND `NAME` IN ('Mỏ Đá', 'Mỏ Đá Mài')
ORDER BY `id`;
