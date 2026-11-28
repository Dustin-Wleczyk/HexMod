package at.petrak.hexcasting.mixin;

import at.petrak.hexcasting.api.mod.HexConfig;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.loot.AddPerWorldPatternToScrollFunc;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the original configured Ancient Scroll offer after vanilla trader offers are generated. */
@Mixin(WanderingTrader.class)
public abstract class MixinWanderingTrader {
    @Inject(method = "updateTrades(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("RETURN"))
    private void hexcasting$addAncientScrollOffer(ServerLevel level, CallbackInfo ci) {
        var trader = (WanderingTrader) (Object) this;
        RandomSource random = trader.getRandom();
        if (random.nextFloat() >= HexConfig.server().traderScrollChance()) return;

        var offers = trader.getOffers();
        if (offers.size() <= 5) return;

        ItemStack scroll = new ItemStack(HexItems.SCROLL_LARGE.get());
        AddPerWorldPatternToScrollFunc.doStatic(scroll, random, level.getServer().overworld());
        scroll.set(HexDataComponents.NEEDS_PURCHASE.get(), Unit.INSTANCE);
        offers.set(5, new MerchantOffer(new ItemCost(Items.EMERALD, 12), scroll, 1, 1, 1));
    }
}
