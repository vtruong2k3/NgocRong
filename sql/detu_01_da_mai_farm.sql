-- DETU-01: đăng ký map farm F2P Mỏ Đá ở ID 185.
-- Dùng bản đồ hang động 160 đã kiểm chứng; giữ nguyên map sự kiện và asset 164.

SELECT `id`, `NAME`, `tile_id`, `bg_id`
FROM map_template
WHERE `id` IN (164, 185);

START TRANSACTION;

INSERT INTO `map_template`
    (`id`, `NAME`, `zones`, `max_player`, `data`, `type`, `planet_id`, `bg_type`, `tile_id`, `bg_id`, `waypoints`, `mobs`, `npcs`, `is_map_double`)
SELECT 185, 'Mỏ Đá', 30, 12, '[0,2,0,9,8]', 0, 2, 0, 31, 18, '[]',
       '[[80,21,1500000000,132,168],[81,21,2000000000,540,168],[80,21,1500000000,708,600],[81,21,2000000000,1212,648],[80,21,1500000000,876,1080],[81,21,2000000000,1308,144],[80,21,1500000000,348,576],[81,21,2000000000,756,168],[80,21,1500000000,372,1320],[81,21,2000000000,1164,1584],[80,21,1500000000,1308,1824],[81,21,2000000000,684,1824],[80,21,1500000000,492,576],[81,21,2000000000,156,888],[80,21,1500000000,1068,288],[81,21,2000000000,996,1824],[80,21,1500000000,1140,1704]]',
       '[[39,300,168]]', 0
WHERE NOT EXISTS (SELECT 1 FROM map_template WHERE `id` = 185);

-- Chuẩn hóa hàng map farm 185 do bản thử trước tạo; không sửa ID185 mang tên khác.
UPDATE `map_template`
SET `NAME` = 'Mỏ Đá',
    `mobs` = '[[80,21,1500000000,132,168],[81,21,2000000000,540,168],[80,21,1500000000,708,600],[81,21,2000000000,1212,648],[80,21,1500000000,876,1080],[81,21,2000000000,1308,144],[80,21,1500000000,348,576],[81,21,2000000000,756,168],[80,21,1500000000,372,1320],[81,21,2000000000,1164,1584],[80,21,1500000000,1308,1824],[81,21,2000000000,684,1824],[80,21,1500000000,492,576],[81,21,2000000000,156,888],[80,21,1500000000,1068,288],[81,21,2000000000,996,1824],[80,21,1500000000,1140,1704]]',
    `npcs` = '[[39,300,168]]'
WHERE `id` = 185
  AND `NAME` = 'Mỏ Đá Mài'
  AND `type` = 0
  AND `tile_id` = 31
  AND `bg_id` = 18
  AND `npcs` = '[[39,72,192]]';

-- Mỏ Đá đã cài: chỉ đưa Santa mặc định lên mặt sàn, giữ nguyên quái và NPC tùy chỉnh.
UPDATE `map_template`
SET `npcs` = '[[39,300,168]]'
WHERE `id` = 185 AND `NAME` = 'Mỏ Đá'
  AND `type` = 0 AND `tile_id` = 31 AND `bg_id` = 18
  AND `npcs` = '[[39,120,192]]';

-- Chỉ xóa hàng map 164 do phiên bản farm cũ tạo; không đụng map 164 tên khác.
DELETE FROM `map_template`
WHERE `id` = 164
  AND `NAME` = 'Mỏ Đá Mài'
  AND `type` = 0
  AND `tile_id` = 31
  AND `bg_id` = 18
  AND `npcs` = '[[39,72,192]]';

COMMIT;

-- Hậu kiểm: ID 185 là farm; ID 164 cũ phải được giữ nếu có tên khác.
SELECT `id`, `NAME`, `zones`, `tile_id`, `bg_id`, `mobs`, `npcs`
FROM map_template
WHERE `id` IN (164, 185)
ORDER BY `id`;
