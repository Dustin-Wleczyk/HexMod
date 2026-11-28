package at.petrak.hexcasting.server;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.math.EulerPathFinder;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.math.HexSignature;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.api.utils.HexUtils;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.lib.hex.HexSpecialHandlers;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;

/**
 * Maps angle sigs to resource locations and their preferred start dir so we can look them up in the main registry
 * Save this on the world in case the random algorithm changes.
 */
public class ScrungledPatternsSave extends SavedData {
    public static final String DATA_VERSION = "0.1.0";
    public static final String TAG_SAVED_DATA = "hexcasting.per-world-patterns." + DATA_VERSION;
    private static final String TAG_DIR = "startDir";
    private static final String TAG_KEY = "key";

    /**
     * Maps scrungled signatures to their keys.
     */
    private static final TagKey<ActionRegistryEntry> LEGACY_FIXED_PER_WORLD =
        HexTags.Actions.create("legacy_fixed_per_world_pattern");

    private final Map<HexSignature, PerWorldEntry> lookup;

    /**
     * Reverse-maps resource keys to their signature; you can use that in {@code lookup}.
     * <p>
     * This way we can look up things if we know their resource key, for commands and such
     */
    private final Map<ResourceKey<ActionRegistryEntry>, HexSignature> reverseLookup;

    private ScrungledPatternsSave(Map<HexSignature, PerWorldEntry> lookup) {
        this.lookup = lookup;
        this.reverseLookup = new HashMap<>();
        this.lookup.forEach((sig, entry) -> {
            if (!entry.legacyAlias()) this.reverseLookup.put(entry.key, sig);
        });
    }

    @Nullable
    public PerWorldEntry lookup(HexSignature signature) {
        return this.lookup.get(signature);
    }

    @Nullable
    public Pair<HexSignature, PerWorldEntry> lookupReverse(ResourceKey<ActionRegistryEntry> key) {
        var sig = this.reverseLookup.get(key);
        if (sig == null) return null;

        return Pair.of(sig, this.lookup.get(sig));
    }

    public static final com.mojang.serialization.Codec<PerWorldEntry> ENTRY_CODEC =
        com.mojang.serialization.codecs.RecordCodecBuilder.create(instance -> instance.group(
            com.mojang.serialization.Codec.BYTE.xmap(value -> HexDir.getEntries().get(value),
                dir -> (byte) dir.ordinal()).fieldOf(TAG_DIR).forGetter(PerWorldEntry::canonicalStartDir),
            net.minecraft.resources.Identifier.CODEC.xmap(id -> ResourceKey.create(HexActions.REGISTRY.key(), id),
                ResourceKey::identifier).fieldOf(TAG_KEY).forGetter(PerWorldEntry::key),
            com.mojang.serialization.Codec.BOOL.optionalFieldOf("legacyAlias", false)
                .forGetter(PerWorldEntry::legacyAlias)
        ).apply(instance, (dir, key, legacyAlias) -> new PerWorldEntry(key, dir, legacyAlias)));
    // Retain the original on-disk map fields and reconstruct the reverse index.
    public static final com.mojang.serialization.Codec<ScrungledPatternsSave> CODEC =
        com.mojang.serialization.Codec.unboundedMap(com.mojang.serialization.Codec.STRING, ENTRY_CODEC)
            .xmap(entries -> {
                var map = new HashMap<HexSignature, PerWorldEntry>();
                entries.forEach((sig, entry) -> map.put(HexSignature.fromAnglesStringUnchecked(sig), entry));
                return new ScrungledPatternsSave(map);
            }, save -> {
                var map = new HashMap<String, PerWorldEntry>();
                save.lookup.forEach((sig, entry) -> map.put(sig.toAnglesString(), entry));
                return map;
            });
    public static final net.minecraft.world.level.saveddata.SavedDataType<ScrungledPatternsSave> TYPE =
        new net.minecraft.world.level.saveddata.SavedDataType<>(
            at.petrak.hexcasting.api.HexAPI.modLoc("per-world-patterns." + DATA_VERSION),
            level -> createFromScratch(java.util.Objects.requireNonNull(level).getSeed()), ignored -> CODEC);

    public static ScrungledPatternsSave createFromScratch(long seed) {
        var map = new HashMap<HexSignature, PerWorldEntry>();

        var registry = HexActions.REGISTRY;

        // TODO: this version of the code doesn't have overlap protection
        // this means if some hilarious funny person makes a great spell that has the same shape as a normal spell
        // there might be overlap.
        // I'm going to file that under "don't do that"
        // (the number literal phial incident won't happen though because we check for special handlers first now)
        for (var key : registry.registryKeySet()) {
            var entry = registry.getValue(key);
            if (HexUtils.isOfTag(registry, key, HexTags.Actions.PER_WORLD_PATTERN)) {
                var scrungledPat = EulerPathFinder.findAltDrawing(entry.prototype(), seed);
                map.put(scrungledPat.getSignature(), new PerWorldEntry(key, scrungledPat.getOrientation(), false));
            }
        }

        var out = new ScrungledPatternsSave(map);
        out.setDirty();
        return out;
    }

    /** Add restored registrations to an older world without changing its other learned drawings. */
    public static void restoreFixedDrawings(ServerLevel overworld, boolean existingWorld, Set<HexSignature> normalDrawings) {
        var registry = HexActions.REGISTRY;
        var restored = new ArrayList<ResourceKey<ActionRegistryEntry>>();
        for (var holder : registry.getTagOrEmpty(LEGACY_FIXED_PER_WORLD)) {
            if (holder.is(HexTags.Actions.PER_WORLD_PATTERN)) holder.unwrapKey().ifPresent(restored::add);
        }
        if (restored.isEmpty()) return;

        var prior = overworld.getDataStorage().get(TYPE);
        var save = prior != null ? prior : open(overworld);
        var reserved = new HashSet<>(normalDrawings);
        for (var key : restored) reserved.add(registry.getOrThrow(key).value().prototype().getSignature());
        for (var key : restored) {
            var fixed = registry.getOrThrow(key).value().prototype();
            if (!save.reverseLookup.containsKey(key)) {
                var seeded = EulerPathFinder.findAltDrawing(fixed, overworld.getSeed(),
                    draw -> !reserved.contains(draw.getSignature()) && !save.lookup.containsKey(draw.getSignature()));
                if (normalDrawings.contains(seeded.getSignature()) || save.lookup.containsKey(seeded.getSignature())) {
                    at.petrak.hexcasting.api.HexAPI.LOGGER.warn("No free world-specific drawing for {}", key.identifier());
                    continue;
                }
                save.lookup.put(seeded.getSignature(), new PerWorldEntry(key, seeded.getOrientation(), false));
                save.reverseLookup.put(key, seeded.getSignature());
                save.setDirty();
            } else if (prior != null || !existingWorld) {
                // A refreshed or newly created world already has the correct mapping.
                continue;
            }
            if (existingWorld || prior != null) save.addFixedAlias(key, fixed, normalDrawings);
        }
    }

    private void addFixedAlias(ResourceKey<ActionRegistryEntry> key, HexPattern fixed, Set<HexSignature> normalDrawings) {
        var signature = fixed.getSignature();
        if (!normalDrawings.contains(signature)
            && lookup.putIfAbsent(signature, new PerWorldEntry(key, fixed.getOrientation(), true)) == null) {
            setDirty();
        }
    }

    public static ScrungledPatternsSave open(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public record PerWorldEntry(ResourceKey<ActionRegistryEntry> key, HexDir canonicalStartDir, boolean legacyAlias) {
    }
}
