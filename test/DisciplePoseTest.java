import data.IconProvider;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import org.json.simple.JSONArray;
import org.json.simple.JSONValue;

/** Dựng các tư thế mẫu để kiểm tra điểm nối, không phụ thuộc cache NR_part trên máy chạy test. */
final class DisciplePoseTest {
    // Mỗi nhóm là (ô, x, độ cao) trước khi cộng dx/dy của part. Hai dáng đứng
    // đối chiếu với ảnh V231 x2. Các tổ hợp khác mô phỏng chuyển động để rà lề PNG.
    private static final int[][] POSES = {
        {0, -13, 34, 1, -9, 17, 1, -8, 10},
        {0, -13, 34, 1, -9, 16, 1, -8, 10},
        {1, -10, 33, 2, -8, 16, 2, -10, 11},
        {1, -9, 32, 3, -11, 15, 3, -12, 10},
        {1, -9, 34, 4, -7, 17, 4, -8, 11},
        {1, -10, 34, 5, -9, 17, 5, -12, 11},
        {1, -9, 33, 6, -8, 16, 6, -10, 10},
        {0, -13, 34, 0, -8, 21, 0, -8, 14},
        {0, -13, 34, 7, -13, 20, 7, -5, 17},
        {0, -13, 34, 8, -16, 28, 8, -5, 13},
        {0, -11, 34, 9, -7, 31, 9, -12, 9},
        {0, -12, 34, 10, -7, 19, 10, -3, 25},
        {0, -14, 34, 11, -10, 19, 11, -3, 25},
        {0, -13, 34, 12, -8, 21, 12, -11, 27},
        {0, -13, 34, 13, -12, 16, 1, -8, 10},
        {0, -13, 34, 14, -8, 18, 1, -8, 10},
        {0, -13, 34, 15, -6, 19, 9, -12, 9},
    };

    private record Frame(int icon, int dx, int dy) {}

    private static Frame[][] readParts() throws IOException {
        String seed = Files.readString(Path.of("nro.sql"));
        String migration = Files.readString(Path.of("sql/detu_vip_lan_sam_parts.sql"));
        String rollback = Files.readString(Path.of("sql/detu_vip_lan_sam_parts_rollback.sql"));
        Frame[][] parts = new Frame[3][];
        int[] counts = {2, 16, 13};
        int firstIcon = 16093;
        for (int type = 0; type < 3; type++) {
            int id = 1689 + type;
            String key = id + ", " + type + ", '";
            String line = seed.lines().filter(s -> s.startsWith("(" + key + "[[")).findFirst().orElseThrow();
            String data = line.substring(line.indexOf('['), line.lastIndexOf(']') + 1);
            require(migration.contains("SELECT " + key + data + "'") &&
                    migration.contains("UPDATE part SET `data` = '" + data + "'") &&
                    rollback.contains("'" + data + "'"), "SQL không đồng bộ part " + id);
            JSONArray rows = (JSONArray) JSONValue.parse(data);
            require(rows.size() == counts[type] + 1 &&
                    rows.get(counts[type]).toString().equals(type == 2 ? "[2954,0,0]" : "[2955,0,0]"),
                    "Sai số khung hoặc ô trống cuối part " + id);
            parts[type] = new Frame[counts[type]];
            Set<Integer> seen = new HashSet<>();
            for (int slot = 0; slot < counts[type]; slot++) {
                JSONArray row = (JSONArray) rows.get(slot);
                int icon = Math.toIntExact((long) row.get(0));
                require(icon >= firstIcon && icon < firstIcon + counts[type] && seen.add(icon),
                        "Sai hoặc trùng icon " + icon + " trong part " + id);
                parts[type][slot] = new Frame(icon, Byte.parseByte(row.get(1).toString()),
                        Byte.parseByte(row.get(2).toString()));
            }
            firstIcon += counts[type];
        }
        return parts;
    }

    private record Layer(BufferedImage image, int x, int y) {
        boolean solid(int px, int py) {
            int u = px - x, v = py - y;
            return u >= 0 && u < image.getWidth() && v >= 0 && v < image.getHeight()
                    && (image.getRGB(u, v) >>> 24) >= 128;
        }

        int overlap(Layer other, int rows) {
            int count = 0;
            for (int py = y; py < y + rows; py++) {
                for (int px = x; px < x + image.getWidth(); px++) {
                    if (solid(px, py) && other.solid(px, py)) count++;
                }
            }
            return count;
        }

        int spanAt(int py) {
            int left = x, right = x + image.getWidth() - 1;
            while (left <= right && !solid(left, py)) left++;
            while (right >= left && !solid(right, py)) right--;
            return right - left + 1;
        }
    }

    private static Layer layer(Frame[] part, int[] pose, int i, int zoom) throws IOException {
        Frame f = part[pose[i]];
        byte[] png = IconProvider.DEFAULT.loadIcon(zoom, f.icon);
        return new Layer(ImageIO.read(new ByteArrayInputStream(png)),
                (pose[i + 1] + f.dx) * zoom, (f.dy - pose[i + 2]) * zoom);
    }

    private static void checkJaw(Layer head, Layer body, int headSlot, int zoom, boolean raised, String label) {
        // V231 vẽ thân sau đầu. Hai nhịp đứng dùng chung thân, lệch nhau đúng một đơn vị.
        // Chỉ cho mép giáp lấn đường hàm (thêm 1 px do làm tròn), không được chạm nét miệng.
        int chinX = headSlot == 0 ? 58 : 55;
        int mouthY = (headSlot == 0 ? 97 : 98) * zoom / 4;
        for (int u = 0; u < head.image.getWidth(); u++) {
            int px = head.x + u;
            int bottom = head.y + head.image.getHeight() - 1;
            while (bottom >= head.y && !head.solid(px, bottom)) bottom--;
            if (u >= (chinX - 9) * zoom / 4 && u < (chinX + 8) * zoom / 4) {
                require(bottom >= head.y && body.solid(px, bottom + 1), "Hở dưới cằm ở cột " + u + label);
            }
            int maxOverlap = raised ? zoom + 1 : 1;
            for (int py = head.y; py <= bottom; py++) {
                if (!head.solid(px, py) || !body.solid(px, py)) continue;
                boolean mouth = u >= 15 * zoom && u < (65 * zoom + 2) / 4 && py <= head.y + mouthY;
                require(!mouth && py > bottom - maxOverlap && py >= head.y + 24 * zoom,
                        "Giáp đè mặt ở (" + u + "," + (py - head.y) + ")" + label);
            }
        }
    }

    static void verify() throws IOException {
        Frame[][] parts = readParts();
        for (int slot = 0; slot < 2; slot++) {
            Frame frame = parts[0][slot];
            BufferedImage head = ImageIO.read(new ByteArrayInputStream(IconProvider.DEFAULT.loadIcon(4, frame.icon)));
            int chinY = slot == 0 ? 105 : 107;
            for (int y = chinY + 1; y < head.getHeight(); y++) {
                for (int x = 0; x < head.getWidth(); x++) {
                    require((head.getRGB(x, y) >>> 24) == 0, "Còn cổ trên đầu rời " + frame.icon);
                }
            }
        }
        for (int zoom = 1; zoom <= 4; zoom++) {
            for (int index = 0; index < POSES.length; index++) {
                int[] pose = POSES[index];
                Layer head = layer(parts[0], pose, 0, zoom);
                Layer body = layer(parts[1], pose, 3, zoom);
                Layer legs = layer(parts[2], pose, 6, zoom);
                String label = " tại tư thế " + index + " x" + zoom;
                checkJaw(head, body, pose[0], zoom, index == 0, label);
                require(body.overlap(legs, body.image.getHeight()) >= 8 * zoom * zoom, "Hở eo" + label);
                if (index < 2) {
                    require(body.spanAt(-19 * zoom) > legs.spanAt(-8 * zoom), "Vai hẹp hơn đùi" + label);
                    // Chặn hồi quy phình to/dài cổ như v14 (~208 px ở x4), giữ chiều cao đứng ngang chuẩn Rose (~176 px ở x4).
                    int topHeadY = Integer.MAX_VALUE;
                    for (int v = 0; v < head.image.getHeight() && topHeadY == Integer.MAX_VALUE; v++) {
                        for (int u = 0; u < head.image.getWidth(); u++) {
                            if ((head.image.getRGB(u, v) >>> 24) >= 128) {
                                topHeadY = head.y + v;
                                break;
                            }
                        }
                    }
                    int bottomFootY = Integer.MIN_VALUE;
                    for (int v = legs.image.getHeight() - 1; v >= 0 && bottomFootY == Integer.MIN_VALUE; v--) {
                        for (int u = 0; u < legs.image.getWidth(); u++) {
                            if ((legs.image.getRGB(u, v) >>> 24) >= 128) {
                                bottomFootY = legs.y + v;
                                break;
                            }
                        }
                    }
                    require(bottomFootY - topHeadY <= 46 * zoom, "Nhân vật cao quá chuẩn NRO" + label);
                    // Kiểm tra đúng trục nhân vật, không để một tay hoặc một gối che lỗi lệch.
                    require(body.solid(0, -15 * zoom) && legs.solid(0, -14 * zoom), "Lệch hông" + label);
                    // Hai nhịp dùng chung 16111: đũng quần phải còn nối bên dưới khóa đai.
                    for (int x = -zoom; x < zoom; x++) {
                        require(legs.solid(x, -8 * zoom), "Khe giữa đùi ăn vào đai" + label);
                    }
                    require(!legs.solid(0, -4 * zoom), "Hai ống chân dính liền" + label);
                    int left = 0, right = 0;
                    for (int x = -20 * zoom; x <= 20 * zoom; x++) {
                        if (legs.solid(x, 0)) {
                            left = Math.min(left, x);
                            right = Math.max(right, x);
                        }
                    }
                    require(left < -3 * zoom && right >= 3 * zoom && Math.abs(left + right) <= 3 * zoom,
                            "Hai chân không cân trên bóng" + label);
                    int leftSole = 0, rightSole = 0;
                    for (int y = 0; y < legs.y + legs.image.getHeight(); y++) {
                        if (legs.solid(-4 * zoom, y)) leftSole = y;
                        if (legs.solid(4 * zoom, y)) rightSole = y;
                    }
                    require(leftSole == rightSole, "Hai đế giày lệch nhau" + label);
                    for (int y = 2 * zoom; y < legs.y + legs.image.getHeight(); y++) {
                        for (int x = legs.x; x < legs.x + legs.image.getWidth(); x++) {
                            require(!legs.solid(x, y), "Đế giày thấp hơn bóng" + label);
                        }
                    }
                }
            }
        }
        // Bảo vệ hồi quy: bố cục v13 cũ khiến cổ áo đè nặng lên vùng mặt trong thứ tự vẽ V231.
        Layer v13Head = new Layer(
                ImageIO.read(new ByteArrayInputStream(IconProvider.DEFAULT.loadIcon(4, 16031))),
                (-13 - 3) * 4, (-17 - 34) * 4);
        Layer v13Body = new Layer(
                ImageIO.read(new ByteArrayInputStream(IconProvider.DEFAULT.loadIcon(4, 16037))),
                (-9 - 5) * 4, (-13 - 17) * 4);
        require(v13Head.overlap(v13Body, 117) > 40,
                "Không tái hiện được lỗi che cằm ở dữ liệu v13 cũ");
    }

    private static void require(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }
}
