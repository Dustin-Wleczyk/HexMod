package at.petrak.hexcasting.common.lib;

import at.petrak.hexcasting.api.casting.eval.sideeffects.EvalSound;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import static at.petrak.hexcasting.api.HexAPI.modLoc;

/** Original registry keys, restored with each registry's value implementation. */
public class HexRegistries {
    public static final ResourceKey<Registry<at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredientType<?>>> BRAINSWEEPEE_INGREDIENT=ResourceKey.createRegistryKey(modLoc("brainsweepee_ingredient"));
    public static final ResourceKey<Registry<at.petrak.hexcasting.common.recipe.ingredient.state.StateIngredientType<?>>> STATE_INGREDIENT=ResourceKey.createRegistryKey(modLoc("state_ingredient"));
    public static final ResourceKey<Registry<at.petrak.hexcasting.api.casting.arithmetic.Arithmetic>> ARITHMETIC = at.petrak.hexcasting.api.HexRegistries.ARITHMETIC;
    public static final ResourceKey<Registry<at.petrak.hexcasting.api.casting.castables.SpecialHandler.Factory<?>>> SPECIAL_HANDLER = at.petrak.hexcasting.api.HexRegistries.SPECIAL_HANDLER;
    public static final ResourceKey<Registry<at.petrak.hexcasting.api.casting.ActionRegistryEntry>> ACTION = at.petrak.hexcasting.api.HexRegistries.ACTION;
    public static final ResourceKey<Registry<at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame.Type<?>>> CONTINUATION_TYPE = at.petrak.hexcasting.api.HexRegistries.CONTINUATION_TYPE;
    public static final ResourceKey<Registry<ImageComponentType<?>>> IMAGE_COMPONENT = at.petrak.hexcasting.api.HexRegistries.IMAGE_COMPONENT;
    public static final ResourceKey<Registry<IotaType<?>>> IOTA_TYPE = at.petrak.hexcasting.api.HexRegistries.IOTA_TYPE;
    public static final ResourceKey<Registry<EvalSound>> EVAL_SOUND = at.petrak.hexcasting.api.HexRegistries.EVAL_SOUND;
}
