package at.petrak.hexcasting.api.mod;

import at.petrak.hexcasting.api.misc.MediaConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;

import static at.petrak.hexcasting.api.HexAPI.modLoc;

public class HexStatistics {
    private static final net.neoforged.neoforge.registries.DeferredRegister<Identifier> REGISTER =
        net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.CUSTOM_STAT, "hexcasting");
    private static final java.util.Map<Identifier, StatFormatter> FORMATTERS = new java.util.LinkedHashMap<>();
    public static final Identifier MEDIA_USED = makeCustomStat("media_used",
        mediamount -> StatFormatter.DEFAULT.format((int) (mediamount / MediaConstants.DUST_UNIT)));
    public static final Identifier MEDIA_OVERCAST = makeCustomStat("media_overcast",
        mediamount -> StatFormatter.DEFAULT.format((int) (mediamount / MediaConstants.DUST_UNIT)));
    public static final Identifier PATTERNS_DRAWN = makeCustomStat("patterns_drawn", StatFormatter.DEFAULT);
    public static final Identifier SPELLS_CAST = makeCustomStat("spells_cast", StatFormatter.DEFAULT);


    public static void register(net.neoforged.bus.api.IEventBus bus) {
        REGISTER.register(bus);
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
            event.enqueueWork(() -> FORMATTERS.forEach((id, formatter) -> Stats.CUSTOM.get(id, formatter))));
    }

    private static Identifier makeCustomStat(String key, StatFormatter formatter) {
        Identifier resourcelocation = modLoc(key);
        REGISTER.register(key, () -> resourcelocation);
        FORMATTERS.put(resourcelocation, formatter);
        return resourcelocation;
    }
}
