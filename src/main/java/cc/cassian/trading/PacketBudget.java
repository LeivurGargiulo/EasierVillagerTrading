package cc.cassian.trading;

/** Counts click packets sent in the current client tick, so trading can never flood the server. */
public final class PacketBudget {
    public static final int MIN_LIMIT = 6;
    public static final int MAX_LIMIT = 2000;

    private int spent = 0;

    /** Clamp a configured limit to a sane range. */
    public static int clampLimit(int configured) {
        return Math.max(MIN_LIMIT, Math.min(MAX_LIMIT, configured));
    }

    public void reset() {
        spent = 0;
    }

    public void spend(int packets) {
        spent += packets;
    }

    public int spent() {
        return spent;
    }

    public boolean exhausted(int limit) {
        return spent >= clampLimit(limit);
    }
}
