package data;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Loads icon PNG bytes for client zoom levels 1..4, falling back to scaled x4 assets when x1..x3 are absent.
 */
public final class IconProvider {

    public static final int REFERENCE_ZOOM = 4;
    public static final int DEFAULT_MAX_CACHE_ENTRIES = 4096;
    public static final IconProvider DEFAULT = new IconProvider(Paths.get("data", "icon"));

    private final Path iconRoot;
    private final int maxCacheEntries;
    private final Map<Long, byte[]> scaledCache;

    public IconProvider(Path iconRoot) {
        this(iconRoot, DEFAULT_MAX_CACHE_ENTRIES);
    }

    public IconProvider(Path iconRoot, int maxCacheEntries) {
        this.iconRoot = iconRoot;
        this.maxCacheEntries = Math.max(0, maxCacheEntries);
        this.scaledCache = this.maxCacheEntries == 0
                ? null
                : Collections.synchronizedMap(new LinkedHashMap<Long, byte[]>(256, 0.75f, true) {
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<Long, byte[]> eldest) {
                        return size() > IconProvider.this.maxCacheEntries;
                    }
                });
    }

    /** Returns PNG bytes for the given zoom level (1..4) and non-negative icon ID, or null when unavailable. */
    public byte[] loadIcon(int zoomLevel, int iconId) {
        if (iconRoot == null || zoomLevel < 1 || zoomLevel > REFERENCE_ZOOM || iconId < 0) {
            return null;
        }
        Path canonicalRoot;
        try {
            if (!Files.isDirectory(iconRoot)) {
                return null;
            }
            canonicalRoot = iconRoot.toAbsolutePath().normalize().toRealPath();
        } catch (IOException e) {
            return null;
        }

        byte[] exact = readIconFile(canonicalRoot, zoomLevel, iconId);
        if (exact != null && exact.length > 0) {
            return exact;
        }
        if (zoomLevel == REFERENCE_ZOOM) {
            return null;
        }

        long cacheKey = cacheKey(zoomLevel, iconId);
        if (scaledCache != null) {
            byte[] cached = scaledCache.get(cacheKey);
            if (cached != null) {
                return cached;
            }
        }

        byte[] referenceBytes = readIconFile(canonicalRoot, REFERENCE_ZOOM, iconId);
        if (referenceBytes == null || referenceBytes.length == 0) {
            return null;
        }

        byte[] scaled = scaleFromReference(referenceBytes, zoomLevel);
        if (scaled != null && scaled.length > 0 && scaledCache != null) {
            scaledCache.put(cacheKey, scaled);
        }
        return scaled;
    }

    /** Returns the current number of cached scaled icons (for diagnostics and tests). */
    public int cachedCount() {
        return scaledCache == null ? 0 : scaledCache.size();
    }

    private static byte[] readIconFile(Path canonicalRoot, int zoomLevel, int iconId) {
        try {
            Path candidate = canonicalRoot.resolve("x" + zoomLevel).resolve(iconId + ".png").normalize();
            if (!candidate.startsWith(canonicalRoot) || !Files.isRegularFile(candidate)) {
                return null;
            }
            Path canonicalFile = candidate.toRealPath();
            if (!canonicalFile.startsWith(canonicalRoot)) {
                return null;
            }
            return Files.readAllBytes(canonicalFile);
        } catch (IOException e) {
            return null;
        }
    }

    private static byte[] scaleFromReference(byte[] referenceBytes, int zoomLevel) {
        try (ByteArrayInputStream in = new ByteArrayInputStream(referenceBytes)) {
            BufferedImage source = ImageIO.read(in);
            if (source == null || source.getWidth() <= 0 || source.getHeight() <= 0) {
                return null;
            }
            double ratio = zoomLevel / (double) REFERENCE_ZOOM;
            int targetWidth = Math.max(1, (int) Math.round(source.getWidth() * ratio));
            int targetHeight = Math.max(1, (int) Math.round(source.getHeight() * ratio));
            BufferedImage scaled = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = scaled.createGraphics();
            try {
                graphics.setComposite(AlphaComposite.Src);
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.drawImage(source, 0, 0, targetWidth, targetHeight, null);
            } finally {
                graphics.dispose();
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(128, referenceBytes.length / 2));
            if (!ImageIO.write(scaled, "png", out)) {
                return null;
            }
            return out.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }

    private static long cacheKey(int zoomLevel, int iconId) {
        return (((long) zoomLevel) << 32) | (iconId & 0xFFFFFFFFL);
    }
}
