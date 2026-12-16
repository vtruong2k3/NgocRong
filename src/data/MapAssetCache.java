package data;

import java.io.DataOutput;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import utils.Logger;

/**
 * Bounded, versioned, immutable-view cache for map background and effect binary files loaded in {@code Zone.mapInfo}.
 */
public final class MapAssetCache {

    public enum AssetType {
        ITEM_BG("item_bg_map_data"),
        EFF_MAP("eff_map");

        private final String folder;

        AssetType(String folder) {
            this.folder = folder;
        }

        public String folder() {
            return folder;
        }
    }

    public enum AssetStatus {
        LOADED,
        MISSING,
        EMPTY,
        ERROR
    }

    public static final int DEFAULT_MAX_ENTRIES = 1024;
    public static final long DEFAULT_MAX_BYTES = 8L * 1024L * 1024L;
    private static final byte[] EMPTY_BYTES = new byte[0];

    public static final MapAssetCache DEFAULT = new MapAssetCache(
            Paths.get("data", "map"), DEFAULT_MAX_ENTRIES, DEFAULT_MAX_BYTES);

    public static final class AssetEntry {
        private final AssetStatus status;
        private final long version;
        private final byte[] data;

        private AssetEntry(AssetStatus status, long version, byte[] data) {
            this.status = status;
            this.version = version;
            this.data = data == null ? EMPTY_BYTES : data;
        }

        public AssetStatus status() {
            return status;
        }

        public long version() {
            return version;
        }

        public int byteLength() {
            return data.length;
        }

        public boolean hasContent() {
            return status == AssetStatus.LOADED && data.length > 0;
        }

        /** Returns an immutable defensive copy of the cached bytes. */
        public byte[] bytesCopy() {
            return data.length == 0 ? EMPTY_BYTES : Arrays.copyOf(data, data.length);
        }

        /** Writes the cached asset directly without extra array copies, or short(0) when absent/empty/error. */
        public void writeTo(DataOutput out) throws IOException {
            if (hasContent()) {
                out.write(data);
            } else {
                out.writeShort(0);
            }
        }
    }

    public record CacheStats(
            long version,
            int entryCount,
            long totalBytes,
            long diskReads,
            long cacheHits,
            long errorCount) {
    }

    private record CacheKey(AssetType type, int mapId) {
    }

    private final Path mapRootDir;
    private final int maxEntries;
    private final long maxBytes;
    private final Object lock = new Object();
    private final Map<CacheKey, AssetEntry> entries;
    private final AtomicLong version = new AtomicLong(1L);
    private final AtomicLong diskReads = new AtomicLong();
    private final AtomicLong cacheHits = new AtomicLong();
    private final AtomicLong errorCount = new AtomicLong();
    private long totalBytes;

    public MapAssetCache(Path mapRootDir, int maxEntries, long maxBytes) {
        if (mapRootDir == null || maxEntries <= 0 || maxBytes < 0) {
            throw new IllegalArgumentException("invalid map asset cache configuration");
        }
        this.mapRootDir = mapRootDir.toAbsolutePath().normalize();
        this.maxEntries = maxEntries;
        this.maxBytes = maxBytes;
        this.entries = new LinkedHashMap<>(64, 0.75f, true);
    }

    /** Looks up a map asset from memory cache, loading from disk at most once per cache version. */
    public AssetEntry getOrLoad(AssetType type, int mapId) {
        if (type == null || mapId < 0) {
            errorCount.incrementAndGet();
            return new AssetEntry(AssetStatus.ERROR, version.get(), EMPTY_BYTES);
        }
        CacheKey key = new CacheKey(type, mapId);
        long currentVersion;
        synchronized (lock) {
            AssetEntry cached = entries.get(key);
            if (cached != null) {
                cacheHits.incrementAndGet();
                return cached;
            }
            currentVersion = version.get();
        }

        AssetEntry loaded = readFromDisk(type, mapId, currentVersion);
        if (loaded.status() == AssetStatus.ERROR) {
            return loaded;
        }

        synchronized (lock) {
            if (version.get() != currentVersion) {
                // Reload invalidated this snapshot while reading; let next lookup fetch fresh state.
                return loaded;
            }
            AssetEntry existing = entries.get(key);
            if (existing != null) {
                return existing;
            }
            if (loaded.byteLength() <= maxBytes) {
                putBoundedLocked(key, loaded);
            }
            return loaded;
        }
    }

    /** Writes cached asset bytes directly to the protocol stream, or {@code short(0)} when absent or invalid. */
    public AssetEntry writeAssetOrZero(AssetType type, int mapId, DataOutput out) throws IOException {
        AssetEntry entry = getOrLoad(type, mapId);
        entry.writeTo(out);
        return entry;
    }

    /** Preloads assets for the known map IDs once at startup. */
    public void preloadMaps(Collection<Integer> mapIds) {
        if (mapIds == null) {
            return;
        }
        for (Integer mapId : mapIds) {
            if (mapId != null && mapId >= 0) {
                getOrLoad(AssetType.ITEM_BG, mapId);
                getOrLoad(AssetType.EFF_MAP, mapId);
            }
        }
    }

    /** Increments the asset version and clears cached entries so updated disk assets are reloaded lazily. */
    public long reload() {
        synchronized (lock) {
            entries.clear();
            totalBytes = 0L;
            return version.incrementAndGet();
        }
    }

    public long getVersion() {
        return version.get();
    }

    public CacheStats stats() {
        synchronized (lock) {
            return new CacheStats(
                    version.get(),
                    entries.size(),
                    totalBytes,
                    diskReads.get(),
                    cacheHits.get(),
                    errorCount.get());
        }
    }

    private void putBoundedLocked(CacheKey key, AssetEntry entry) {
        entries.put(key, entry);
        totalBytes += entry.byteLength();
        Iterator<Map.Entry<CacheKey, AssetEntry>> it = entries.entrySet().iterator();
        while (it.hasNext() && (entries.size() > maxEntries || totalBytes > maxBytes)) {
            Map.Entry<CacheKey, AssetEntry> eldest = it.next();
            if (eldest.getKey().equals(key) && entries.size() == 1) {
                break;
            }
            totalBytes -= eldest.getValue().byteLength();
            it.remove();
        }
    }

    private AssetEntry readFromDisk(AssetType type, int mapId, long snapVersion) {
        diskReads.incrementAndGet();
        Path folderDir = mapRootDir.resolve(type.folder()).normalize();
        Path filePath = folderDir.resolve(Integer.toString(mapId)).normalize();
        if (!filePath.startsWith(folderDir)) {
            errorCount.incrementAndGet();
            Logger.warningln("MapAssetCache blocked out-of-root path for map=" + mapId + ", type=" + type);
            return new AssetEntry(AssetStatus.ERROR, snapVersion, EMPTY_BYTES);
        }
        if (Files.notExists(filePath)) {
            return new AssetEntry(AssetStatus.MISSING, snapVersion, EMPTY_BYTES);
        }
        try {
            if (Files.isSymbolicLink(filePath) && !filePath.toRealPath().startsWith(folderDir.toRealPath())) {
                errorCount.incrementAndGet();
                Logger.warningln("MapAssetCache blocked symlink outside root for map=" + mapId + ", type=" + type);
                return new AssetEntry(AssetStatus.ERROR, snapVersion, EMPTY_BYTES);
            }
            if (!Files.isRegularFile(filePath)) {
                errorCount.incrementAndGet();
                Logger.warningln("MapAssetCache non-regular asset for map=" + mapId + ", path=" + filePath);
                return new AssetEntry(AssetStatus.ERROR, snapVersion, EMPTY_BYTES);
            }
            byte[] raw = Files.readAllBytes(filePath);
            if (raw.length == 0) {
                return new AssetEntry(AssetStatus.EMPTY, snapVersion, EMPTY_BYTES);
            }
            return new AssetEntry(AssetStatus.LOADED, snapVersion, raw);
        } catch (IOException e) {
            errorCount.incrementAndGet();
            Logger.warningln("MapAssetCache failed reading map=" + mapId + " (" + filePath + "): " + e.getMessage());
            return new AssetEntry(AssetStatus.ERROR, snapVersion, EMPTY_BYTES);
        }
    }
}
