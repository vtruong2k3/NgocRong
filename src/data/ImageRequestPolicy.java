package data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import java.util.Set;

/** Validation and canonical path resolution for named client images. */
public final class ImageRequestPolicy {

    private static final Pattern IMAGE_NAME = Pattern.compile("[A-Za-z0-9_-]{1,128}");

    private ImageRequestPolicy() {
    }

    public static boolean isAllowedRequest(String imageName, int zoomLevel, Set<String> allowedNames) {
        return isValidName(imageName)
                && zoomLevel >= 1 && zoomLevel <= 4
                && allowedNames != null && allowedNames.contains(imageName);
    }

    /** Returns a canonical image path contained by the canonical root, or null when rejected. */
    public static Path resolveImage(Path imageRoot, int zoomLevel, String imageName) throws IOException {
        if (imageRoot == null || !isValidName(imageName)
                || zoomLevel < 1 || zoomLevel > 4) {
            return null;
        }
        Path canonicalRoot = imageRoot.toAbsolutePath().normalize().toRealPath();
        Path candidate = canonicalRoot.resolve("x" + zoomLevel).resolve(imageName + ".png").normalize();
        if (!candidate.startsWith(canonicalRoot) || !Files.isRegularFile(candidate)) {
            return null;
        }
        Path canonicalImage = candidate.toRealPath();
        return canonicalImage.startsWith(canonicalRoot) ? canonicalImage : null;
    }

    private static boolean isValidName(String imageName) {
        return imageName != null && IMAGE_NAME.matcher(imageName).matches();
    }
}
