package cc.cassian.trading.mixins;

import cc.cassian.trading.VillagerTrading;
import cc.cassian.trading.network.EmeraldBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Server: before an offer's payment is moved into the trade slots, turn emerald blocks into emeralds if short. */
@Mixin(MerchantMenu.class)
public abstract class MerchantMenuMixin {
    @Shadow
    @Final
    private Merchant trader;

    @Shadow
    public abstract MerchantOffers getOffers();

    @Inject(method = "tryMoveItems", at = @At("HEAD"))
    private void vtp$unCraftEmeraldBlocks(int index, CallbackInfo ci) {
        if (!(VillagerTrading.CONFIG.decompressEmeraldBlocks || VillagerTrading.CONFIG.decompressMaterialBlocks) || !(trader.getTradingPlayer() instanceof ServerPlayer player)) {
            return;
        }
        MerchantOffers offers = getOffers();
        if (offers != null && index >= 0 && index < offers.size()) {
            EmeraldBlocks.prepare(player, (MerchantMenu) (Object) this, offers.get(index));
        }
    }
}
