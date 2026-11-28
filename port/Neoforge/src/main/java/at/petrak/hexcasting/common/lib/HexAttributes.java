package at.petrak.hexcasting.common.lib;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

import static at.petrak.hexcasting.api.HexAPI.MOD_ID;

public class HexAttributes {
    private static final DeferredRegister<Attribute> REGISTER = DeferredRegister.create(Registries.ATTRIBUTE, "hexcasting");

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }

    public static final Holder<Attribute> GRID_ZOOM = REGISTER.register("grid_zoom", () -> new RangedAttribute(
            MOD_ID + ".attributes.grid_zoom", 1.0, 0.5, 4.0).setSyncable(true));

    /**
     * Whether you have the lens overlay when looking at something. 0 = no, > 0 = yes.
     */
    public static final Holder<Attribute> SCRY_SIGHT = REGISTER.register("scry_sight", () -> new RangedAttribute(
            MOD_ID + ".attributes.scry_sight", 0.0, 0.0, 1.0).setSyncable(true));

    //whether the player is allowed to use staffcasting and scrying lenses
    public static final Holder<Attribute> FEEBLE_MIND = REGISTER.register("feeble_mind", () -> new RangedAttribute(
            MOD_ID + ".attributes.feeble_mind", 0.0, 0.0, 1.0).setSyncable(true));

    //a multiplier to adjust media consumption across the board
    public static final Holder<Attribute> MEDIA_CONSUMPTION_MODIFIER = REGISTER.register("media_consumption", () -> new RangedAttribute(
            MOD_ID + ".attributes.media_consumption", 1.0, 0.0, Double.MAX_VALUE).setSyncable(true));

    public static final Holder<Attribute> AMBIT_RADIUS = REGISTER.register("ambit_radius", () -> new RangedAttribute(
            MOD_ID + ".attributes.ambit_radius", 32.0 /* original PlayerBasedCastEnv.DEFAULT_AMBIT_RADIUS */, 0.0, Double.MAX_VALUE).setSyncable(true));

    public static final Holder<Attribute> SENTINEL_RADIUS = REGISTER.register("sentinel_radius", () -> new RangedAttribute(
            MOD_ID + ".attributes.sentinel_radius", 16.0 /* original PlayerBasedCastEnv.DEFAULT_SENTINEL_RADIUS */, 0.0, Double.MAX_VALUE).setSyncable(true));
}
