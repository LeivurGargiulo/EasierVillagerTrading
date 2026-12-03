package cc.cassian.trading.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;

public class ModConfig extends WrappedConfig {

    @Comment("Whether the mod should be enabled.")
    @Comment("You can also temporarily disable the mod by holding CTRL.")
    public boolean enabled = true;

    @Comment("Holding right click on a trade repeats it every this many ticks (0-40, 20 ticks = 1 second).")
    @Comment("0 repeats every tick.")
    public int repeatDelayTicks = 6;



}