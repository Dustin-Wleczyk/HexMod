package at.petrak.hexcasting.common.lib;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

import static at.petrak.hexcasting.api.HexAPI.modLoc;

public class HexSounds {
    private static final DeferredRegister<SoundEvent> REGISTER = DeferredRegister.create(Registries.SOUND_EVENT, "hexcasting");

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
    }

    public static final Holder<SoundEvent> START_PATTERN = REGISTER.register("casting.pattern.start", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.pattern.start")));
    public static final Holder<SoundEvent> ADD_TO_PATTERN = REGISTER.register("casting.pattern.add_segment", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.pattern.add_segment")));

    public static final Holder<SoundEvent> CASTING_AMBIANCE = REGISTER.register("casting.ambiance", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.ambiance")));

    public static final Holder<SoundEvent> CAST_NORMAL = REGISTER.register("casting.cast.normal", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.cast.normal")));
    public static final Holder<SoundEvent> CAST_SPELL = REGISTER.register("casting.cast.spell", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.cast.spell")));
    public static final Holder<SoundEvent> CAST_HERMES = REGISTER.register("casting.cast.hermes", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.cast.hermes")));
    public static final Holder<SoundEvent> CAST_THOTH = REGISTER.register("casting.cast.thoth", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.cast.thoth")));
    public static final Holder<SoundEvent> CAST_FAILURE = REGISTER.register("casting.cast.fail", () ->
        SoundEvent.createVariableRangeEvent(modLoc("casting.cast.fail")));

    public static final Holder<SoundEvent> ABACUS = REGISTER.register("abacus", () ->
        SoundEvent.createVariableRangeEvent(modLoc("abacus")));
    public static final Holder<SoundEvent> ABACUS_SHAKE = REGISTER.register("abacus.shake", () ->
        SoundEvent.createVariableRangeEvent(modLoc("abacus.shake")));

    public static final Holder<SoundEvent> STAFF_RESET = REGISTER.register("staff.reset", () ->
        SoundEvent.createVariableRangeEvent(modLoc("staff.reset")));

    public static final Holder<SoundEvent> SPELL_CIRCLE_FIND_BLOCK = REGISTER.register("spellcircle.find_block", () ->
        SoundEvent.createVariableRangeEvent(modLoc("spellcircle.find_block")));
    public static final Holder<SoundEvent> SPELL_CIRCLE_FAIL = REGISTER.register("spellcircle.fail", () ->
        SoundEvent.createVariableRangeEvent(modLoc("spellcircle.fail")));

    public static final Holder<SoundEvent> SCROLL_DUST = REGISTER.register("scroll.dust", () ->
        SoundEvent.createVariableRangeEvent(modLoc("scroll.dust")));
    public static final Holder<SoundEvent> SCROLL_SCRIBBLE = REGISTER.register("scroll.scribble", () ->
        SoundEvent.createVariableRangeEvent(modLoc("scroll.scribble")));

    public static final Holder<SoundEvent> IMPETUS_LOOK_TICK = REGISTER.register("impetus.fletcher.tick", () ->
        SoundEvent.createVariableRangeEvent(modLoc("impetus.fletcher.tick")));
    public static final Holder<SoundEvent> IMPETUS_REDSTONE_DING = REGISTER.register("impetus.redstone.register", () ->
        SoundEvent.createVariableRangeEvent(modLoc("impetus.redstone.register")));
    public static final Holder<SoundEvent> IMPETUS_REDSTONE_CLEAR = REGISTER.register("impetus.redstone.clear", () ->
        SoundEvent.createVariableRangeEvent(modLoc("impetus.redstone.clear")));

    public static final Holder<SoundEvent> READ_LORE_FRAGMENT = REGISTER.register("lore_fragment.read", () ->
        SoundEvent.createVariableRangeEvent(modLoc("lore_fragment.read")));

    public static final Holder<SoundEvent> FLIGHT_AMBIENCE = REGISTER.register("flight.ambience", () ->
        SoundEvent.createVariableRangeEvent(modLoc("flight.ambience")));
    public static final Holder<SoundEvent> FLIGHT_FINISH = REGISTER.register("flight.finish", () ->
        SoundEvent.createVariableRangeEvent(modLoc("flight.finish")));
}
