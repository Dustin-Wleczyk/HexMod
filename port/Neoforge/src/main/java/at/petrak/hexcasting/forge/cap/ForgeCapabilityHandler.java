package at.petrak.hexcasting.forge.cap;

import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.item.MediaHolderItem;
import at.petrak.hexcasting.api.item.PigmentItem;
import at.petrak.hexcasting.forge.cap.adimpl.CapItemPigment;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.forge.cap.adimpl.CapItemIotaHolder;
import at.petrak.hexcasting.api.item.VariantItem;
import at.petrak.hexcasting.api.mod.HexConfig;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.forge.cap.adimpl.CapItemMediaHolder;
import at.petrak.hexcasting.forge.cap.adimpl.CapItemVariantItem;
import at.petrak.hexcasting.forge.cap.adimpl.CapStaticMediaHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Original media/variant providers, restored independently of iota/hex holders. */
public class ForgeCapabilityHandler {
    public static void registerCaps(RegisterCapabilitiesEvent evt) {
        for (Item item : BuiltInRegistries.ITEM) {
            if(item instanceof at.petrak.hexcasting.api.item.HexHolderItem holder)
                evt.registerItem(HexCapabilities.Item.STORED_HEX,(stack,ctx) -> new at.petrak.hexcasting.forge.cap.adimpl.CapItemHexHolder(holder,stack),item);
            if (item instanceof PigmentItem holder)
                evt.registerItem(HexCapabilities.Item.COLOR, (stack, ctx) -> new CapItemPigment(holder, stack), item);
            if (item instanceof IotaHolderItem holder)
                evt.registerItem(HexCapabilities.Item.IOTA, (stack, ctx) -> new CapItemIotaHolder(holder, stack), item);
            if (item instanceof MediaHolderItem holder)
                evt.registerItem(HexCapabilities.Item.MEDIA, (stack, ctx) -> new CapItemMediaHolder(holder, stack), item);
            if (item instanceof VariantItem holder)
                evt.registerItem(HexCapabilities.Item.VARIANT_ITEM, (stack, ctx) -> new CapItemVariantItem(holder, stack), item);
        }
        evt.registerItem(HexCapabilities.Item.MEDIA,
                (stack, ctx) -> new CapStaticMediaHolder(HexConfig.common()::dustMediaAmount, ADMediaHolder.AMETHYST_DUST_PRIORITY, stack),
                HexItems.AMETHYST_DUST.get());
        evt.registerItem(HexCapabilities.Item.MEDIA,
                (stack, ctx) -> new CapStaticMediaHolder(HexConfig.common()::shardMediaAmount, ADMediaHolder.AMETHYST_SHARD_PRIORITY, stack),
                Items.AMETHYST_SHARD);
        evt.registerItem(HexCapabilities.Item.MEDIA,
                (stack, ctx) -> new CapStaticMediaHolder(HexConfig.common()::chargedCrystalMediaAmount, ADMediaHolder.CHARGED_AMETHYST_PRIORITY, stack),
                HexItems.CHARGED_AMETHYST.get());
        evt.registerItem(HexCapabilities.Item.IOTA,
            (stack, ctx) -> new at.petrak.hexcasting.forge.cap.adimpl.CapStaticIotaHolder(
                value -> new at.petrak.hexcasting.api.casting.iota.DoubleIota(Math.PI * value.getCount()), stack), Items.PUMPKIN_PIE);
        evt.registerEntity(HexCapabilities.Entity.IOTA, at.petrak.hexcasting.common.entities.HexEntities.WALL_SCROLL.get(),
            (entity,ctx)->new at.petrak.hexcasting.api.addldata.ItemDelegatingEntityIotaHolder.ToWallScroll(entity));
        evt.registerEntity(HexCapabilities.Entity.IOTA, net.minecraft.world.entity.EntityTypes.ITEM,
            (entity, ctx) -> new at.petrak.hexcasting.api.addldata.ItemDelegatingEntityIotaHolder.ToItemEntity(entity));
        evt.registerEntity(HexCapabilities.Entity.IOTA, net.minecraft.world.entity.EntityTypes.ITEM_FRAME,
            (entity, ctx) -> new at.petrak.hexcasting.api.addldata.ItemDelegatingEntityIotaHolder.ToItemFrame(entity));
    }
}
