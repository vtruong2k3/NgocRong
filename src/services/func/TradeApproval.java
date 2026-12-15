package services.func;

/** Tracks locks and confirmations against one immutable version of a trade offer. */
public final class TradeApproval {

    public enum Status {
        NOT_LOCKED,
        WAITING,
        COMPLETE
    }

    private long offerVersion;
    private final long[] lockedVersions = {-1, -1};
    private final long[] acceptedVersions = {-1, -1};

    public long offerVersion() {
        return offerVersion;
    }

    public void offerChanged() {
        offerVersion++;
        lockedVersions[0] = -1;
        lockedVersions[1] = -1;
        acceptedVersions[0] = -1;
        acceptedVersions[1] = -1;
    }

    public void lock(int playerIndex) {
        checkPlayerIndex(playerIndex);
        lockedVersions[playerIndex] = offerVersion;
    }

    public Status accept(int playerIndex) {
        checkPlayerIndex(playerIndex);
        if (lockedVersions[0] != offerVersion || lockedVersions[1] != offerVersion) {
            return Status.NOT_LOCKED;
        }
        acceptedVersions[playerIndex] = offerVersion;
        return acceptedVersions[0] == offerVersion && acceptedVersions[1] == offerVersion
                ? Status.COMPLETE : Status.WAITING;
    }

    public byte acceptedCount() {
        return (byte) ((acceptedVersions[0] == offerVersion ? 1 : 0)
                + (acceptedVersions[1] == offerVersion ? 1 : 0));
    }

    private static void checkPlayerIndex(int playerIndex) {
        if (playerIndex < 0 || playerIndex > 1) {
            throw new IllegalArgumentException("trade player index must be 0 or 1");
        }
    }
}
