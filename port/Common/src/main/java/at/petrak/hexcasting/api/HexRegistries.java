package at.petrak.hexcasting.api;

import at.petrak.hexcasting.api.HexAPI;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.castables.SpecialHandler;
import at.petrak.hexcasting.api.casting.eval.sideeffects.EvalSound;
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/** Stable registry keys intended for Hex Casting addons and public API types. */
public final class HexRegistries {
    private HexRegistries() {}

    public static final ResourceKey<Registry<Arithmetic>> ARITHMETIC = key("arithmetic");
    public static final ResourceKey<Registry<SpecialHandler.Factory<?>>> SPECIAL_HANDLER = key("special_handler");
    public static final ResourceKey<Registry<ActionRegistryEntry>> ACTION = key("action");
    public static final ResourceKey<Registry<ContinuationFrame.Type<?>>> CONTINUATION_TYPE = key("continuation_type");
    public static final ResourceKey<Registry<ImageComponentType<?>>> IMAGE_COMPONENT = key("image_component");
    public static final ResourceKey<Registry<IotaType<?>>> IOTA_TYPE = key("iota_type");
    public static final ResourceKey<Registry<EvalSound>> EVAL_SOUND = key("eval_sound");

    private static <T> ResourceKey<Registry<T>> key(String path) {
        return ResourceKey.createRegistryKey(HexAPI.modLoc(path));
    }
}
