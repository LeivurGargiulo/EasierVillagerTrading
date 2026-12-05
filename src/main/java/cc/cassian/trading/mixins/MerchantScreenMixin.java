/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cc.cassian.trading.mixins;

import cc.cassian.trading.AutoTrade;
import cc.cassian.trading.RetryState;
import cc.cassian.trading.VillagerTrading;
import cc.cassian.trading.client.BulkTradeClient;
import cc.cassian.trading.network.BulkTradePlan;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
//? if >26 {
import static net.minecraft.world.inventory.ContainerInput.QUICK_MOVE;
//?} else {
/*import static net.minecraft.world.inventory.ClickType.QUICK_MOVE;
*///?}
import net.minecraft.world.inventory.MerchantMenu;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
    
    @Shadow private int shopItem;
    @Shadow private void postButtonClick() {}

    /** True only while a click is being forwarded to the trade button / the selected offer is being traded. */
    private boolean vtp$rightClickTrade = false;
    /** How many trades the current press may do (AutoTrade.ONE / STACK / ALL). */
    private int vtp$tradeLimit = AutoTrade.ONE;

    /** Trade button currently held with a mouse button, and ticks since the last (re)trade. */
    private Button vtp$heldButton = null;
    private MouseButtonEvent vtp$heldEvent = null;
    private int vtp$heldMouseButton = 0;
    private int vtp$heldTicks = 0;
    /** True once the hold-start delay has passed and the trade is repeating. */
    private boolean vtp$holdStarted = false;

    /** Trade index the server currently has selected (-1 = unknown). Re-selecting it only wastes packets. */
    private int vtp$selectedOnServer = -1;
    /** Trades still owed for a Shift + click stack, spread over several ticks. */
    private int vtp$stackRemaining = 0;
    private int vtp$stackIdleTicks = 0;
    /** How many stacks the current STACK press is after (1 for Shift + click, 9 / 27 for the bulk fallback). */
    private int vtp$stackMultiplier = 1;

    /** Retry button: keeps trading the selected offer until nothing more can be traded. */
    private final RetryState vtp$retry = new RetryState();
    private Button vtp$retryButton = null;
    /** The x1 / x9 / x27 buttons. */
    private final List<Button> vtp$bulkButtons = new ArrayList<>();
    private AutoTrade.Result vtp$lastResult = AutoTrade.Result.TRADED;

    public MerchantScreenMixin(MerchantMenu merchantContainer_1, Inventory playerInventory_1, Component text_1) {
        super(merchantContainer_1, playerInventory_1, text_1);
    }

    @Inject(method="init", at=@At("RETURN"))
    private void vtp$addButtons(CallbackInfo ci) {
        vtp$retryButton = null;
        vtp$bulkButtons.clear();
        int y = this.topPos + this.imageHeight + 2;
        if (VillagerTrading.CONFIG.showRetryButton) {
            vtp$retryButton = Button.builder(vtp$retryLabel(), button -> {
                if (vtp$retry.isActive()) {
                    vtp$retry.stop();
                } else if (VillagerTrading.CONFIG.enabled) {
                    vtp$retry.start(shopItem);
                }
                button.setMessage(vtp$retryLabel());
            }).bounds(this.leftPos + 5, y, 88, 20).build();
            this.addRenderableWidget(vtp$retryButton);
            y += 22;
        }
        if (VillagerTrading.CONFIG.showBulkButtons) {
            int x = this.leftPos + 5;
            for (int stacks : BulkTradePlan.ALLOWED_STACKS) {
                Button bulk = Button.builder(Component.literal("x" + stacks), button -> vtp$bulkTrade(stacks))
                        .bounds(x, y, 28, 20)
                        .tooltip(Tooltip.create(Component.translatable("villagertradingplus.bulk.tooltip", stacks)))
                        .build();
                vtp$bulkButtons.add(bulk);
                this.addRenderableWidget(bulk);
                x += 30;
            }
        }
    }

    /** One of our own buttons (not a trade offer button). */
    private boolean vtp$isOwnButton(GuiEventListener child) {
        return child == vtp$retryButton || vtp$bulkButtons.contains(child);
    }

    /**
     * Buy {@code stacks} stacks of the selected offer. With this mod on the server it is one packet;
     * otherwise (or while dropping, which only the client path supports) it is the slower client stack engine.
     */
    private void vtp$bulkTrade(int stacks) {
        if (!VillagerTrading.CONFIG.enabled || Minecraft.getInstance().hasControlDown()) {
            return;
        }
        AutoTrade trader = (AutoTrade) this;
        if (trader.stackTrades(shopItem) <= 0) {
            return; // nothing selected / no offers
        }
        if (!trader.isDropHeld() && BulkTradeClient.available()) {
            BulkTradeClient.send(shopItem, stacks, VillagerTrading.CONFIG.bulkTradesPerTick);
            vtp$selectedOnServer = shopItem;
            return;
        }
        vtp$rightClickTrade = true;
        vtp$tradeLimit = AutoTrade.STACK;
        vtp$stackMultiplier = stacks;
        try {
            this.postButtonClick();
        } finally {
            vtp$rightClickTrade = false;
            vtp$tradeLimit = AutoTrade.ONE;
            vtp$stackMultiplier = 1;
        }
    }

    private Component vtp$retryLabel() {
        return Component.translatable(vtp$retry.isActive() ? "villagertradingplus.retry.on" : "villagertradingplus.retry.off");
    }
    
    @Inject(method="postButtonClick", at=@At("HEAD"), cancellable=true)
    private void vtp$skipRedundantSelect(CallbackInfo ci) {
        boolean ours = vtp$rightClickTrade && VillagerTrading.CONFIG.enabled && !Minecraft.getInstance().hasControlDown();
        if (ours && shopItem == vtp$selectedOnServer) {
            // Already selected on the server: skip the select packet and the input slot shuffling.
            vtp$trade();
            ci.cancel();
            return;
        }
        vtp$selectedOnServer = shopItem;
    }

    @Inject(method="postButtonClick", at=@At("RETURN"))
    public void tradeOnSetRecipeIndex(CallbackInfo ci) {
        if (!vtp$rightClickTrade || Minecraft.getInstance().hasControlDown() || !VillagerTrading.CONFIG.enabled) {
            return;
        }
        // Return what the vanilla auto-fill put into the input slots (only if there is something to move).
        AutoTrade trader = (AutoTrade) this;
        trader.notePackets(1); // the select packet vanilla just sent
        if (!this.menu.getSlot(0).getItem().isEmpty()) {
            trader.notePackets(1);
            this.slotClicked(null, 0, 0, QUICK_MOVE);
        }
        if (!this.menu.getSlot(1).getItem().isEmpty()) {
            trader.notePackets(1);
            this.slotClicked(null, 1, 0, QUICK_MOVE);
        }
        vtp$trade();
    }

    /** Runs the trade for the current press: one trade, a stack (spread over ticks), or a batch. */
    private void vtp$trade() {
        AutoTrade trader = (AutoTrade) this;
        vtp$stackRemaining = 0;
        if (vtp$tradeLimit == AutoTrade.STACK) {
            int total = trader.stackTrades(shopItem) * vtp$stackMultiplier;
            vtp$lastResult = trader.trade(shopItem, total);
            vtp$stackRemaining = vtp$lastResult == AutoTrade.Result.TRADED ? total - trader.lastTradeCount() : 0;
            vtp$stackIdleTicks = 0;
        } else {
            vtp$lastResult = trader.trade(shopItem, vtp$tradeLimit);
        }
    }

    /** Continue a Shift + click stack on the following ticks, a few trades at a time. */
    private void vtp$continueStack() {
        if (vtp$stackRemaining <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!VillagerTrading.CONFIG.enabled || mc.hasControlDown() || vtp$stackIdleTicks > 40) {
            vtp$stackRemaining = 0;
            return;
        }
        AutoTrade trader = (AutoTrade) this;
        AutoTrade.Result result = trader.trade(shopItem, vtp$stackRemaining);
        int done = trader.lastTradeCount();
        vtp$stackRemaining -= done;
        // Nothing done means we are waiting for the server to catch up; don't wait forever.
        // (Running out of packet budget is not the server being slow.)
        vtp$stackIdleTicks = done == 0 && !trader.budgetExhausted() ? vtp$stackIdleTicks + 1 : 0;
        if (result != AutoTrade.Result.TRADED) {
            vtp$stackRemaining = 0;
        }
    }

    @Inject(method="mouseClicked", at=@At("HEAD"), cancellable=true)
    public void tradeOnClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        // Left or right click on a trade button selects it and trades (each configurable).
        int mouseButton = event.button();
        // Button numbers differ between versions (left is 0 before 26.2 and 1 after), so use the constants.
        boolean allowed = mouseButton == InputConstants.MOUSE_BUTTON_LEFT ? VillagerTrading.CONFIG.tradeOnLeftClick
                : mouseButton == InputConstants.MOUSE_BUTTON_RIGHT && VillagerTrading.CONFIG.tradeOnRightClick;
        if (!allowed || !VillagerTrading.CONFIG.enabled || Minecraft.getInstance().hasControlDown()) {
            return;
        }
        for (GuiEventListener child : this.children()) {
            if (!vtp$isOwnButton(child) && child instanceof Button button && button.active && button.visible
                    && button.isMouseOver(event.x(), event.y())) {
                vtp$press(button, event);
                vtp$heldButton = button;
                vtp$heldEvent = event;
                vtp$heldMouseButton = mouseButton;
                vtp$heldTicks = 0;
                vtp$holdStarted = false;
                cir.setReturnValue(true);
                return;
            }
        }
    }

    private void vtp$press(Button button, MouseButtonEvent event) {
        Minecraft mc = Minecraft.getInstance();
        button.playDownSound(mc.getSoundManager());
        vtp$rightClickTrade = true;
        // Shift + click trades a whole stack of the result.
        vtp$tradeLimit = VillagerTrading.CONFIG.shiftClickTradesStack && mc.hasShiftDown() ? AutoTrade.STACK : AutoTrade.ONE;
        try {
            button.onPress(event);
        } finally {
            vtp$rightClickTrade = false;
            vtp$tradeLimit = AutoTrade.ONE;
        }
    }

    /** Trade the currently selected offer without going through a button. */
    private AutoTrade.Result vtp$tradeSelected() {
        vtp$lastResult = AutoTrade.Result.TRADED;
        vtp$rightClickTrade = true;
        // Same engine as Shift + hold: one stack per attempt, continued every tick.
        vtp$tradeLimit = AutoTrade.STACK;
        vtp$stackMultiplier = 1;
        try {
            this.postButtonClick();
        } finally {
            vtp$rightClickTrade = false;
            vtp$tradeLimit = AutoTrade.ONE;
        }
        return vtp$lastResult;
    }

    @Override
    public void removed() {
        // Leaving the screen cancels retry and any held trade.
        vtp$retry.stop();
        vtp$heldButton = null;
        vtp$stackRemaining = 0;
        super.removed();
    }

    /** Releasing the mouse button that started a held trade stops the repeat. */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == vtp$heldMouseButton) {
            vtp$heldButton = null;
        }
        return super.mouseReleased(event);
    }

    /** Retry button + holding a mouse button on a trade repeats it (config: repeatDelayTicks). */
    @Override
    protected void containerTick() {
        super.containerTick();
        Minecraft mc = Minecraft.getInstance();
        ((AutoTrade) this).beginTick();
        vtp$continueStack();
        if (vtp$retry.isActive()) {
            if (!VillagerTrading.CONFIG.enabled || mc.hasControlDown()) {
                vtp$retry.stop();
            } else {
                // Same speed setting as hold-to-repeat.
                int delay = Math.max(1, Math.min(40, VillagerTrading.CONFIG.repeatDelayTicks));
                if (vtp$retry.shouldTrade(shopItem, delay, vtp$stackRemaining > 0)) {
                    vtp$retry.report(vtp$tradeSelected(), VillagerTrading.CONFIG.retryOutOfStockTimeoutTicks);
                }
            }
        }
        if (vtp$retryButton != null) {
            vtp$retryButton.setMessage(vtp$retryLabel());
        }
        if (vtp$heldButton == null) {
            return;
        }
        if (!VillagerTrading.CONFIG.holdToRepeat
                || !VillagerTrading.CONFIG.enabled || mc.hasControlDown()
                || !vtp$heldButton.active || !vtp$heldButton.visible || !vtp$heldButton.isHovered()) {
            vtp$heldButton = null;
            return;
        }
        // First wait holdStartDelayTicks, then repeat every repeatDelayTicks.
        int interval = vtp$holdStarted
                ? Math.max(1, Math.min(40, VillagerTrading.CONFIG.repeatDelayTicks))
                : Math.max(1, Math.min(40, VillagerTrading.CONFIG.holdStartDelayTicks));
        if (++vtp$heldTicks >= interval) {
            vtp$heldTicks = 0;
            vtp$holdStarted = true;
            vtp$press(vtp$heldButton, vtp$heldEvent);
        }
    }
}
