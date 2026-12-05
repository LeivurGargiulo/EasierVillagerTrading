package cc.cassian.trading.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;
import folk.sisby.kaleido.lib.quiltconfig.api.values.ValueList;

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

    @Comment("Client side: how many trades per tick you ask the server to do for a x9 / x27 request.")
    @Comment("The server may lower it (see serverMaxTradesPerTick). 2048 makes even x27 happen in a single tick.")
    public int bulkTradesPerTick = 48;

    @Comment("Hard cap on the click packets the client sends per tick while trading (20 ticks = 1 second).")
    @Comment("The default 20 is 400 packets per second at most. Lower is gentler on the server, higher is faster.")
    public int maxPacketsPerTick = 20;

    @Comment("Server side: trades per tick for a bulk request when the client does not ask for a speed (1-2048).")
    public int serverTradesPerTick = 48;

    @Comment("Server side: the most trades per tick any player may ask for (1-2048). This is the server owner's safety cap.")
    @Comment("Raise it (e.g. 2048) if you want x27 to be almost instant; the cost is a short lag spike on the server.")
    public int serverMaxTradesPerTick = 256;

    @Comment("Show the x1 / x9 / x27 buttons that buy that many stacks of the selected offer.")
    public boolean showBulkButtons = true;

    @Comment("Show the favorite trade stars next to the trade list, and a quick-select row for favorited trades the villager has.")
    public boolean showFavorites = true;

    @Comment("Favorited trades (managed by the stars in the trading screen; no need to edit by hand).")
    public ValueList<String> favoriteTrades = ValueList.create("");

    @Comment("Server side: allow players to buy several stacks at once with the bulk buttons.")
    public boolean allowBulkTrade = true;

    @Comment("Holding the drop key while trading drops the traded item on the ground instead of keeping it.")
    public boolean dropKeyDropsResult = true;

    @Comment("Server side (and client checks): when an offer costs emeralds and you are short, emerald blocks in your")
    @Comment("inventory are turned into emeralds (the minimum number of blocks) so the trade goes through.")
    public boolean decompressEmeraldBlocks = true;

    @Comment("Same for other costs (iron, gold, diamond, lapis, redstone, coal, netherite, wheat, slime, dried kelp):")
    @Comment("when short, their storage blocks in your inventory are turned into items so the trade goes through.")
    public boolean decompressMaterialBlocks = true;

    @Comment("Server side: when a bulk trade that pays out emeralds finishes, your loose emeralds are crafted back into")
    @Comment("emerald blocks (nine per block, the remainder stays as emeralds).")
    public boolean compressEmeraldBlocks = true;
}
