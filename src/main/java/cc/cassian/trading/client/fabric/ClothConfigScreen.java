//? fabric {
//? if <26.3 {
/*package cc.cassian.trading.client.fabric;

import cc.cassian.trading.VillagerTrading;
import cc.cassian.trading.config.ModConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/^* Cloth Config screen for {@link ModConfig}. Never touch this class unless Cloth Config is loaded. ^/
final class ClothConfigScreen {

    private static final String KEY = "villagertradingplus.config.";

    private ClothConfigScreen() {}

    static Screen create(Screen parent) {
        ModConfig config = VillagerTrading.CONFIG;
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(KEY + "title"))
                .setSavingRunnable(config::save);
        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Component.translatable(KEY + "general"));

        general.addEntry(entries.startBooleanToggle(label("enabled"), config.enabled)
                .setDefaultValue(true)
                .setTooltip(label("enabled.tooltip"))
                .setSaveConsumer(v -> config.enabled = v).build());
        general.addEntry(entries.startBooleanToggle(label("tradeOnLeftClick"), config.tradeOnLeftClick)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.tradeOnLeftClick = v).build());
        general.addEntry(entries.startBooleanToggle(label("tradeOnRightClick"), config.tradeOnRightClick)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.tradeOnRightClick = v).build());
        general.addEntry(entries.startBooleanToggle(label("holdToRepeat"), config.holdToRepeat)
                .setDefaultValue(false)
                .setSaveConsumer(v -> config.holdToRepeat = v).build());
        general.addEntry(entries.startIntSlider(label("holdStartDelayTicks"), config.holdStartDelayTicks, 0, 40)
                .setDefaultValue(10)
                .setTooltip(label("holdStartDelayTicks.tooltip"))
                .setSaveConsumer(v -> config.holdStartDelayTicks = v).build());
        general.addEntry(entries.startIntSlider(label("repeatDelayTicks"), config.repeatDelayTicks, 0, 40)
                .setDefaultValue(6)
                .setTooltip(label("repeatDelayTicks.tooltip"))
                .setSaveConsumer(v -> config.repeatDelayTicks = v).build());
        general.addEntry(entries.startBooleanToggle(label("shiftClickTradesStack"), config.shiftClickTradesStack)
                .setDefaultValue(true)
                .setTooltip(label("shiftClickTradesStack.tooltip"))
                .setSaveConsumer(v -> config.shiftClickTradesStack = v).build());
        general.addEntry(entries.startBooleanToggle(label("showRetryButton"), config.showRetryButton)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.showRetryButton = v).build());
        general.addEntry(entries.startIntField(label("retryOutOfStockTimeoutTicks"), config.retryOutOfStockTimeoutTicks)
                .setDefaultValue(600)
                .setMin(0)
                .setTooltip(label("retryOutOfStockTimeoutTicks.tooltip"))
                .setSaveConsumer(v -> config.retryOutOfStockTimeoutTicks = v).build());
        general.addEntry(entries.startIntSlider(label("maxTradesPerTick"), config.maxTradesPerTick, 1, 2048)
                .setDefaultValue(8)
                .setTooltip(label("maxTradesPerTick.tooltip"))
                .setSaveConsumer(v -> config.maxTradesPerTick = v).build());
        general.addEntry(entries.startIntSlider(label("maxPacketsPerTick"), config.maxPacketsPerTick, 6, 2000)
                .setDefaultValue(20)
                .setTooltip(label("maxPacketsPerTick.tooltip"))
                .setSaveConsumer(v -> config.maxPacketsPerTick = v).build());
        general.addEntry(entries.startIntSlider(label("bulkTradesPerTick"), config.bulkTradesPerTick, 1, 2048)
                .setDefaultValue(48)
                .setTooltip(label("bulkTradesPerTick.tooltip"))
                .setSaveConsumer(v -> config.bulkTradesPerTick = v).build());
        general.addEntry(entries.startIntSlider(label("serverMaxTradesPerTick"), config.serverMaxTradesPerTick, 1, 2048)
                .setDefaultValue(256)
                .setTooltip(label("serverMaxTradesPerTick.tooltip"))
                .setSaveConsumer(v -> config.serverMaxTradesPerTick = v).build());
        general.addEntry(entries.startIntSlider(label("serverTradesPerTick"), config.serverTradesPerTick, 1, 2048)
                .setDefaultValue(48)
                .setTooltip(label("serverTradesPerTick.tooltip"))
                .setSaveConsumer(v -> config.serverTradesPerTick = v).build());
        general.addEntry(entries.startBooleanToggle(label("showBulkButtons"), config.showBulkButtons)
                .setDefaultValue(true)
                .setSaveConsumer(v -> config.showBulkButtons = v).build());
        general.addEntry(entries.startBooleanToggle(label("showFavorites"), config.showFavorites)
                .setDefaultValue(true)
                .setTooltip(label("showFavorites.tooltip"))
                .setSaveConsumer(v -> config.showFavorites = v).build());
        general.addEntry(entries.startBooleanToggle(label("allowBulkTrade"), config.allowBulkTrade)
                .setDefaultValue(true)
                .setTooltip(label("allowBulkTrade.tooltip"))
                .setSaveConsumer(v -> config.allowBulkTrade = v).build());
        general.addEntry(entries.startBooleanToggle(label("dropKeyDropsResult"), config.dropKeyDropsResult)
                .setDefaultValue(true)
                .setTooltip(label("dropKeyDropsResult.tooltip"))
                .setSaveConsumer(v -> config.dropKeyDropsResult = v).build());

        return builder.build();
    }

    private static Component label(String key) {
        return Component.translatable(KEY + key);
    }
}
*///?}
//?}
