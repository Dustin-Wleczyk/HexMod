package at.petrak.hexcasting.common.items.pigment;

import at.petrak.hexcasting.api.addldata.ADPigment;
import at.petrak.hexcasting.api.item.PigmentItem;
import at.petrak.hexcasting.api.pigment.ColorProvider;
import at.petrak.hexcasting.compat.paucal.PaucalContributorPaletteCompat;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Random;
import java.util.UUID;

/** Deterministic per-owner pigment; the optional Paucal contributor palette is applied when that API is available. */
public final class ItemUUIDPigment extends Item implements PigmentItem {
    public ItemUUIDPigment(Properties properties) { super(properties.stacksTo(1)); }

    @Override public ColorProvider provideColor(ItemStack stack, UUID owner) {
        int[] colors = PaucalContributorPaletteCompat.findColors(owner);
        if (colors == null) {
            var random = new Random(owner.getLeastSignificantBits() ^ owner.getMostSignificantBits());
            float hue1 = random.nextFloat();
            float saturation1 = random.nextFloat(0.4f, 0.8f);
            float brightness1 = random.nextFloat(0.7f, 1.0f);
            float hue2 = random.nextFloat();
            float saturation2 = random.nextFloat(0.7f, 1.0f);
            float brightness2 = random.nextFloat(0.2f, 0.7f);
            colors = new int[]{Mth.hsvToRgb(hue1, saturation1, brightness1) | 0xff000000,
                Mth.hsvToRgb(hue2, saturation2, brightness2) | 0xff000000};
        }
        int[] chosen = colors;
        return new ColorProvider() {
            @Override protected int getRawColor(float time, Vec3 position) {
                return ADPigment.morphBetweenColors(chosen, new Vec3(0.1, 0.1, 0.1), time / 400, position);
            }
        };
    }
}
