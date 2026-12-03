/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cc.cassian.trading.mixins;

import cc.cassian.trading.AutoTrade;
import cc.cassian.trading.VillagerTrading;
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

    /** True only while a right click is being forwarded to the trade button. */
    private boolean vtp$rightClickTrade = false;

    /** Trade button currently held with the right mouse button, and ticks since the last (re)trade. */
    private Button vtp$heldButton = null;
    private MouseButtonEvent vtp$heldEvent = null;
    private int vtp$heldTicks = 0;
    /** Shift + right click: keep retrying every tick while Shift is held, until no more trades are possible. */
    private boolean vtp$autoTrade = false;
    private boolean vtp$canContinue = true;

    public MerchantScreenMixin(MerchantMenu merchantContainer_1, Inventory playerInventory_1, Component text_1) {
        super(merchantContainer_1, playerInventory_1, text_1);
    }
    
    @Inject(method="postButtonClick", at=@At("RETURN"))
    public void tradeOnSetRecipeIndex(CallbackInfo ci) {
        if (!vtp$rightClickTrade || Minecraft.getInstance().hasControlDown() || !VillagerTrading.CONFIG.enabled) {
            return;
        }
        this.slotClicked(null, 0, 0, QUICK_MOVE);
        this.slotClicked(null, 1, 0, QUICK_MOVE);

        vtp$canContinue = ((AutoTrade)this).trade(shopItem);
    }

    @Inject(method="mouseClicked", at=@At("HEAD"), cancellable=true)
    public void tradeOnRightClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        // Right click on a trade button selects it and trades; left click stays vanilla (select only).
        if (event.button() != 1 || !VillagerTrading.CONFIG.enabled || Minecraft.getInstance().hasControlDown()) {
            return;
        }
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button button && button.active && button.visible && button.isMouseOver(event.x(), event.y())) {
                vtp$canContinue = true;
                vtp$autoTrade = Minecraft.getInstance().hasShiftDown();
                vtp$press(button, event);
                vtp$heldButton = button;
                vtp$heldEvent = event;
                vtp$heldTicks = 0;
                cir.setReturnValue(true);
                return;
            }
        }
    }

    private void vtp$press(Button button, MouseButtonEvent event) {
        button.playDownSound(Minecraft.getInstance().getSoundManager());
        vtp$rightClickTrade = true;
        try {
            button.onPress(event);
        } finally {
            vtp$rightClickTrade = false;
        }
    }

    /** Holding right click on a trade button repeats the trade every N ticks (config: repeatDelayTicks, 0-40). */
    @Override
    protected void containerTick() {
        super.containerTick();
        Minecraft mc = Minecraft.getInstance();
        if (vtp$autoTrade) {
            if (!mc.hasShiftDown() || mc.hasControlDown() || !VillagerTrading.CONFIG.enabled
                    || !vtp$canContinue || vtp$heldButton == null || !vtp$heldButton.active) {
                vtp$autoTrade = false;
                vtp$heldButton = null;
                return;
            }
            vtp$press(vtp$heldButton, vtp$heldEvent);
            return;
        }
        if (vtp$heldButton == null) {
            return;
        }
        if (!mc.mouseHandler.isRightPressed() || !VillagerTrading.CONFIG.enabled || mc.hasControlDown()
                || !vtp$heldButton.active || !vtp$heldButton.visible || !vtp$heldButton.isHovered()) {
            vtp$heldButton = null;
            return;
        }
        int delay = Math.max(0, Math.min(40, VillagerTrading.CONFIG.repeatDelayTicks));
        if (++vtp$heldTicks >= Math.max(1, delay)) {
            vtp$heldTicks = 0;
            vtp$press(vtp$heldButton, vtp$heldEvent);
        }
    }
}
