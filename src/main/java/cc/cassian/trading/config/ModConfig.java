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

    @Comment("How long you must hold the mouse button on a trade before it starts repeating, in ticks (0-40).")
    public int holdStartDelayTicks = 10;

    @Comment("How often a held trade and the Retry button repeat, in ticks (0-40, 20 ticks = 1 second).")
    @Comment("0 repeats every tick.")
    public int repeatDelayTicks = 6;

    @Comment("Shift + click on a trade buys a whole stack of the result item.")
    public boolean shiftClickTradesStack = true;

    @Comment("Show the Retry button under the trading screen.")
    @Comment("Retry keeps trading the selected offer until nothing more can be traded, or you leave the screen.")
    public boolean showRetryButton = true;



    @Comment("Retry keeps waiting while an offer is out of stock (the villager may restock).")
    @Comment("It gives up after this many ticks of waiting (20 ticks = 1 second). 0 = never give up.")
    public int retryOutOfStockTimeoutTicks = 600;

    @Comment("Most trades done per tick (1-64). Each trade sends several packets to the server, so this keeps big")
    @Comment("batches (Shift + click, Retry) from flooding it. Bigger batches just continue over the next ticks.")
    public int maxTradesPerTick = 8;

    @Comment("Show the x1 / x9 / x27 buttons that buy that many stacks of the selected offer.")
    public boolean showBulkButtons = true;

    @Comment("Server side: allow players to buy several stacks at once with the bulk buttons.")
    public boolean allowBulkTrade = true;

    @Comment("Holding the drop key while trading drops the traded item on the ground instead of keeping it.")
    public boolean dropKeyDropsResult = true;
}
