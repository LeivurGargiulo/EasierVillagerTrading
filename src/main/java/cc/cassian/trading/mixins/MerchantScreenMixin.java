/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cc.cassian.trading.mixins;

import cc.cassian.trading.AutoTrade;
import cc.cassian.trading.RetryState;
import cc.cassian.trading.VillagerTrading;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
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

    /** Retry button: keeps trading the selected offer until nothing more can be traded. */
    private final RetryState vtp$retry = new RetryState();
    private Button vtp$retryButton = null;
    private AutoTrade.Result vtp$lastResult = AutoTrade.Result.TRADED;

    public MerchantScreenMixin(MerchantMenu merchantContainer_1, Inventory playerInventory_1, Component text_1) {
        super(merchantContainer_1, playerInventory_1, text_1);
    }

    @Inject(method="init", at=@At("RETURN"))
    private void vtp$addRetryButton(CallbackInfo ci) {
        vtp$retryButton = null;
        if (!VillagerTrading.CONFIG.showRetryButton) {
            return;
        }
        vtp$retryButton = Button.builder(vtp$retryLabel(), button -> {
            if (vtp$retry.isActive()) {
                vtp$retry.stop();
            } else if (VillagerTrading.CONFIG.enabled) {
                vtp$retry.start(shopItem);
            }
            button.setMessage(vtp$retryLabel());
        }).bounds(this.leftPos + 5, this.topPos + this.imageHeight + 2, 88, 20).build();
        this.addRenderableWidget(vtp$retryButton);
    }

    private Component vtp$retryLabel() {
        return Component.translatable(vtp$retry.isActive() ? "villagertradingplus.retry.on" : "villagertradingplus.retry.off");
    }
    
    @Inject(method="postButtonClick", at=@At("RETURN"))
    public void tradeOnSetRecipeIndex(CallbackInfo ci) {
        if (!vtp$rightClickTrade || Minecraft.getInstance().hasControlDown() || !VillagerTrading.CONFIG.enabled) {
            return;
        }
        this.slotClicked(null, 0, 0, QUICK_MOVE);
        this.slotClicked(null, 1, 0, QUICK_MOVE);

        vtp$lastResult = ((AutoTrade)this).trade(shopItem, vtp$tradeLimit);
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
            if (child != vtp$retryButton && child instanceof Button button && button.active && button.visible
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
        vtp$tradeLimit = AutoTrade.ALL;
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
        if (vtp$retry.isActive()) {
            if (!VillagerTrading.CONFIG.enabled || mc.hasControlDown()) {
                vtp$retry.stop();
            } else {
                // Same speed setting as hold-to-repeat.
                int delay = Math.max(1, Math.min(40, VillagerTrading.CONFIG.repeatDelayTicks));
                if (vtp$retry.shouldTrade(shopItem, delay)) {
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
