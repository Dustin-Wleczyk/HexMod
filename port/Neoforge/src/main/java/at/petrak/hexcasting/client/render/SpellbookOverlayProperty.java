package at.petrak.hexcasting.client.render;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
public record SpellbookOverlayProperty() implements RangeSelectItemModelProperty {
    public static final MapCodec<SpellbookOverlayProperty> CODEC=MapCodec.unit(new SpellbookOverlayProperty());
    @Override public float get(ItemStack stack,ClientLevel level,ItemOwner owner,int seed) {
        if(!(stack.getItem() instanceof ItemSpellbook item))return 0;
        if(item.readIota(stack)==null&&!stack.has(HexDataComponents.VISUAL_OVERRIDE.get()))return 0;
        return ItemSpellbook.isSealed(stack)?2:1;
    }
    @Override public MapCodec<SpellbookOverlayProperty> type(){return CODEC;}
}
