package cc.cassian.trading.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;

public class ModConfig extends WrappedConfig {

    @Comment("Whether the mod should be enabled.")
    @Comment("You can also temporarily disable the mod by holding CTRL.")
    public boolean enabled = true;



}