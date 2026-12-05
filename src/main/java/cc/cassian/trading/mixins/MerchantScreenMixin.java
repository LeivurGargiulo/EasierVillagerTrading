/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cc.cassian.trading.mixins;

import cc.cassian.trading.AutoTrade;
import cc.cassian.trading.FavoriteTrades;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.Enchantment;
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
    @Shadow private int scrollOff;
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

    /** Favorite stars, one per visible trade row (vanilla shows 7), left of the trade list. */
    private final List<Button> vtp$stars = new ArrayList<>();
    /** Quick-select buttons for favorited trades this villager has, rebuilt when offers / favorites change. */
    private final List<Button> vtp$favButtons = new ArrayList<>();
    private List<Integer> vtp$favIndexes = new ArrayList<>();
    private String vtp$favSignature = null;
    private int vtp$favRowY = 0;
    /** Offer keys, cached per offers object + size (building them is not free). */
    private MerchantOffers vtp$keysFor = null;
    private int vtp$keysSize = -1;
    private List<String> vtp$offerKeys = new ArrayList<>();

    public MerchantScreenMixin(MerchantMenu merchantContainer_1, Inventory playerInventory_1, Component text_1) {
        super(merchantContainer_1, playerInventory_1, text_1);
    }

    @Inject(method="init", at=@At("RETURN"))
    private void vtp$addButtons(CallbackInfo ci) {
        vtp$retryButton = null;
        vtp$bulkButtons.clear();
        vtp$stars.clear();
        vtp$favButtons.clear();
        vtp$favSignature = null;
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
            y += 22;
        }
        vtp$favRowY = y;
        if (VillagerTrading.CONFIG.showFavorites) {
            for (int row = 0; row < 7; row++) {
                int r = row;
                Button star = Button.builder(Component.literal("\u2606"), button -> vtp$toggleFavorite(scrollOff + r))
                        .bounds(this.leftPos - 13, this.topPos + 18 + row * 20, 12, 20)
                        .build();
                star.visible = false;
                vtp$stars.add(star);
                this.addRenderableWidget(star);
            }
        }
    }

    private static String vtp$stackKey(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()) + "x" + stack.getCount() + stack.getComponentsPatch();
    }

    /** Stable id of an offer: base costs + result only (never uses, demand or discounts). */
    private static String vtp$offerKey(MerchantOffer offer) {
        ItemStack b = offer.getCostB();
        return FavoriteTrades.key(vtp$stackKey(offer.getBaseCostA()), b.isEmpty() ? null : vtp$stackKey(b), vtp$stackKey(offer.getResult()));
    }

    private List<String> vtp$keys(MerchantOffers offers) {
        if (offers != vtp$keysFor || offers.size() != vtp$keysSize) {
            vtp$keysFor = offers;
            vtp$keysSize = offers.size();
            vtp$offerKeys = new ArrayList<>();
            for (MerchantOffer offer : offers) {
                vtp$offerKeys.add(vtp$offerKey(offer));
            }
        }
        return vtp$offerKeys;
    }

    private void vtp$toggleFavorite(int index) {
        MerchantOffers offers = this.menu.getOffers();
        if (offers == null || index < 0 || index >= offers.size()) {
            return;
        }
        List<String> favs = new ArrayList<>(VillagerTrading.CONFIG.favoriteTrades);
        FavoriteTrades.toggle(favs, vtp$keys(offers).get(index));
        VillagerTrading.CONFIG.favoriteTrades.clear();
        VillagerTrading.CONFIG.favoriteTrades.addAll(favs);
        VillagerTrading.CONFIG.save();
    }

    /** Short button text for an offer: result count + name (the first enchantment for enchanted books). */
    private static Component vtp$offerLabel(MerchantOffer offer) {
        ItemStack result = offer.getResult();
        var stored = result.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored != null && !stored.isEmpty()) {
            var entry = stored.entrySet().iterator().next();
            return Enchantment.getFullname(entry.getKey(), entry.getIntValue());
        }
        return result.getCount() > 1
                ? Component.literal(result.getCount() + " ").append(result.getHoverName())
                : result.getHoverName();
    }

    /** Keeps the stars and the favorites row in sync with the offers, the scroll and the favorites list. */
    private void vtp$updateFavorites() {
        if (!VillagerTrading.CONFIG.showFavorites) {
            return;
        }
        MerchantOffers offers = this.menu.getOffers();
        int size = offers == null ? 0 : offers.size();
        List<String> favs = new ArrayList<>(VillagerTrading.CONFIG.favoriteTrades);
        List<String> keys = size == 0 ? List.of() : vtp$keys(offers);
        for (int row = 0; row < vtp$stars.size(); row++) {
            Button star = vtp$stars.get(row);
            int idx = scrollOff + row;
            star.visible = idx < size;
            if (star.visible) {
                boolean fav = favs.contains(keys.get(idx));
                star.setMessage(Component.literal(fav ? "\u2605" : "\u2606"));
                star.setTooltip(Tooltip.create(Component.translatable(fav ? "villagertradingplus.favorite.remove" : "villagertradingplus.favorite.add")));
            }
        }
        List<Integer> matches = FavoriteTrades.matches(favs, keys);
        if (matches.size() > 8) {
            matches = matches.subList(0, 8);
        }
        String signature = size + ":" + matches + ":" + favs.hashCode();
        if (!signature.equals(vtp$favSignature)) {
            vtp$favSignature = signature;
            for (Button old : vtp$favButtons) {
                this.removeWidget(old);
            }
            vtp$favButtons.clear();
            vtp$favIndexes = new ArrayList<>(matches);
            for (int i = 0; i < matches.size(); i++) {
                int idx = matches.get(i);
                Button fav = Button.builder(vtp$offerLabel(offers.get(idx)), button -> vtp$selectFavorite(idx))
                        .bounds(this.leftPos + 5 + (i % 2) * 90, vtp$favRowY + (i / 2) * 22, 88, 20)
                        .tooltip(Tooltip.create(Component.translatable("villagertradingplus.favorite.select")))
                        .build();
                vtp$favButtons.add(fav);
                this.addRenderableWidget(fav);
            }
        }
        // Mark the selected favorite.
        for (int i = 0; i < vtp$favButtons.size(); i++) {
            Button fav = vtp$favButtons.get(i);
            int idx = vtp$favIndexes.get(i);
            Component label = vtp$offerLabel(offers.get(idx));
            fav.setMessage(idx == shopItem ? Component.literal("> ").append(label) : label);
        }
    }

    /** Select a favorite like clicking its row (no trade); x1 / x9 / x27 then act on it. */
    private void vtp$selectFavorite(int index) {
        MerchantOffers offers = this.menu.getOffers();
        if (offers == null || index < 0 || index >= offers.size()) {
            return;
        }
        // Scroll it into the visible list so the selection can be seen.
        if (index < scrollOff || index >= scrollOff + 7) {
            scrollOff = Math.max(0, Math.min(index, offers.size() - 7));
        }
        this.shopItem = index;
        this.postButtonClick();
    }

    /** One of our own buttons (not a trade offer button). */
    private boolean vtp$isOwnButton(GuiEventListener child) {
        return child == vtp$retryButton || vtp$bulkButtons.contains(child)
                || vtp$stars.contains(child) || vtp$favButtons.contains(child);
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
        if (trader.isDropHeld() && BulkTradeClient.availableFlags()) {
            // Q held: one packet, the server throws the bought items on the ground.
            BulkTradeClient.sendFlags(shopItem, stacks, VillagerTrading.CONFIG.bulkTradesPerTick, true);
            vtp$selectedOnServer = shopItem;
            return;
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
        vtp$updateFavorites();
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
