-- DETU-01: add head/body/leg icon parts for the Lân Sấm TYPE_VIP appearance.
-- x4 PNG icons 16000..16030 contain 2 head, 16 body, and 13 leg animation frames.
-- IconProvider scales these frames for zoom levels 1..3.
-- A one-time snapshot preserves rows that may have existed before this migration.

CREATE TABLE IF NOT EXISTS detu_lan_sam_parts_backup_20261216 LIKE part;
CREATE TABLE IF NOT EXISTS detu_lan_sam_parts_state_20261216 (
    `id` INT NOT NULL PRIMARY KEY
) ENGINE=InnoDB;

START TRANSACTION;

INSERT IGNORE INTO detu_lan_sam_parts_backup_20261216 (`id`, `type`, `data`)
SELECT p.`id`, p.`type`, p.`data`
FROM part p
WHERE p.`id` IN (1689, 1690, 1691)
  AND NOT EXISTS (
      SELECT 1 FROM detu_lan_sam_parts_state_20261216 WHERE `id` = 1
  );

INSERT IGNORE INTO detu_lan_sam_parts_state_20261216 (`id`) VALUES (1);

-- Upgrade the repeated static frames from the first pass without touching other custom rows.
UPDATE part SET `data` = '[[16000,-1,-21],[16001,-1,-22],[2955,0,0]]'
WHERE `id` = 1689 AND `type` = 0 AND `data` = '[[16000,-1,-21],[16000,-1,-21],[16000,-1,-21]]';
UPDATE part SET `data` = '[[16002,0,-8],[16003,-2,-10],[16004,-3,-10],[16005,-1,-12],[16006,-1,-10],[16007,2,-10],[16008,1,-10],[16009,-20,-15],[16010,0,-11],[16011,-4,-22],[16012,-8,-18],[16013,-3,-14],[16014,0,-13],[16015,0,-12],[16016,-3,-10],[16017,-2,-10],[2955,0,0]]'
WHERE `id` = 1690 AND `type` = 1 AND `data` = '[[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8],[16001,0,-8]]';
UPDATE part SET `data` = '[[16018,5,1],[16019,-1,-4],[16020,-1,-4],[16021,-2,-4],[16022,-1,-6],[16023,0,-6],[16024,-1,-5],[16025,-3,-3],[16026,1,-2],[16027,-3,-7],[16028,4,-7],[16029,-2,-1],[16030,-5,-7],[2954,0,0]]'
WHERE `id` = 1691 AND `type` = 2 AND `data` = '[[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1],[16002,5,1]]';

INSERT IGNORE INTO part (`id`, `type`, `data`)
SELECT 1689, 0, '[[16000,-1,-21],[16001,-1,-22],[2955,0,0]]'
WHERE NOT EXISTS (SELECT 1 FROM part WHERE `id` = 1689);

INSERT IGNORE INTO part (`id`, `type`, `data`)
SELECT 1690, 1, '[[16002,0,-8],[16003,-2,-10],[16004,-3,-10],[16005,-1,-12],[16006,-1,-10],[16007,2,-10],[16008,1,-10],[16009,-20,-15],[16010,0,-11],[16011,-4,-22],[16012,-8,-18],[16013,-3,-14],[16014,0,-13],[16015,0,-12],[16016,-3,-10],[16017,-2,-10],[2955,0,0]]'
WHERE NOT EXISTS (SELECT 1 FROM part WHERE `id` = 1690);

INSERT IGNORE INTO part (`id`, `type`, `data`)
SELECT 1691, 2, '[[16018,5,1],[16019,-1,-4],[16020,-1,-4],[16021,-2,-4],[16022,-1,-6],[16023,0,-6],[16024,-1,-5],[16025,-3,-3],[16026,1,-2],[16027,-3,-7],[16028,4,-7],[16029,-2,-1],[16030,-5,-7],[2954,0,0]]'
WHERE NOT EXISTS (SELECT 1 FROM part WHERE `id` = 1691);

COMMIT;

SELECT `id`, `type`, `data` FROM part WHERE `id` IN (1689, 1690, 1691) ORDER BY `id`;
