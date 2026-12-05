package cc.cassian.trading;

/** State machine behind the Retry button. Plain Java so it can be unit tested. */
public final class RetryState {
    /** While the offer is out of stock, only poke the server this often (ticks). */
    public static final int WAIT_INTERVAL = 20;

    private boolean active;
    private int offer;
    private int ticks;
    private int waitedTicks;
    private boolean waiting;
    /** The first attempt after start() fires right away. */
    private boolean immediate;

    public boolean isActive() {
        return active;
    }

    public void start(int offerIndex) {
        active = true;
        offer = offerIndex;
        ticks = 0;
        waitedTicks = 0;
        waiting = false;
        immediate = true;
    }

    public void stop() {
        active = false;
    }

    /**
     * Call once per tick.
     * @param busy a previous attempt is still being spread over ticks; wait for it without counting the tick.
     * @return true if a trade should be attempted now.
     */
    public boolean shouldTrade(int selectedOffer, int delayTicks, boolean busy) {
        if (!active) {
            return false;
        }
        if (selectedOffer != offer) {
            stop();
            return false;
        }
        if (busy) {
            return false;
        }
        if (immediate) {
            immediate = false;
            ticks = 0;
            return true;
        }
        int interval = waiting ? WAIT_INTERVAL : Math.max(1, delayTicks);
        if (++ticks >= interval) {
            ticks = 0;
            return true;
        }
        return false;
    }

    /** Feed back the outcome of the attempt. @param timeoutTicks 0 = never give up on out of stock. */
    public void report(AutoTrade.Result result, int timeoutTicks) {
        switch (result) {
            case STOP -> stop();
            case WAIT -> {
                waiting = true;
                waitedTicks += WAIT_INTERVAL;
                if (timeoutTicks > 0 && waitedTicks >= timeoutTicks) {
                    stop();
                }
            }
            default -> {
                waiting = false;
                waitedTicks = 0;
            }
        }
    }
}
