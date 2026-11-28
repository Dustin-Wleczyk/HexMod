package at.petrak.hexcasting.mixin.client;

import at.petrak.hexcasting.client.compat.inline.InlineTextExpansion;
import at.petrak.hexcasting.client.compat.inline.InlinePatternGlyphs;
import at.petrak.hexcasting.client.compat.inline.InlineEntityGlyphs;
import net.minecraft.client.resources.language.FormattedBidiReorder;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Direct Component rendering (titles and other unwrapped text) shares whole-text matching. */
@Mixin(FormattedBidiReorder.class)
public abstract class MixinInlineBidiReorder {
    @ModifyVariable(method="reorder",at=@At("HEAD"),argsOnly=true)
    private static FormattedText hexcasting$expandWholeText(FormattedText text){
        return InlineTextExpansion.transform(text,Style.EMPTY,
            value->InlineEntityGlyphs.transform(InlinePatternGlyphs.transform(value)));
    }
}
