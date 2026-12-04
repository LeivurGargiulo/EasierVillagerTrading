package cc.cassian.trading.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;

public class ModConfig extends WrappedConfig {

    @Comment("Whether the mod should be enabled.")
    @Comment("You can also temporarily disable the mod by holding CTRL.")
    public boolean enabled = true;

    @Comment("Left clicking a trade selects it and trades.")
    public boolean tradeOnLeftClick = true;

    @Comment("Right clicking a trade selects it and trades.")
    public boolean tradeOnRightClick = true;

    @Comment("Holding the mouse button on a trade repeats it (one trade per repeat).")
    public boolean holdToRepeat = false;

    @Comment("How often a held trade repeats, in ticks (0-40, 20 ticks = 1 second).")
    @Comment("0 repeats every tick.")
    public int repeatDelayTicks = 6;

    @Comment("Shift + click on a trade buys a whole stack of the result item.")
    public boolean shiftClickTradesStack = true;

    @Comment("Show the Retry button under the trading screen.")
    @Comment("Retry keeps trading the selected offer until nothing more can be traded, or you leave the screen.")
    public boolean showRetryButton = true;

    @Comment("How often Retry trades, in ticks (1-20).")
    public int retryDelayTicks = 1;

    @Comment("How many times Retry attempts a batch per tick (1-10). Higher is faster, if the server keeps up.")
    public int retryAttemptsPerTick = 3;

    @Comment("Retry keeps waiting while an offer is out of stock (the villager may restock).")
    @Comment("It gives up after this many ticks of waiting (20 ticks = 1 second). 0 = never give up.")
    public int retryOutOfStockTimeoutTicks = 600;

    @Comment("Holding the drop key while trading drops the traded item on the ground instead of keeping it.")
    public boolean dropKeyDropsResult = true;
}
