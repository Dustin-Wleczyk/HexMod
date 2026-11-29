package at.petrak.hexcasting.server;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.math.EulerPathFinder;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.math.HexSignature;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.StreamSupport;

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
            HexAPI.modLoc("per-world-patterns." + DATA_VERSION),
            level -> new ScrungledPatternsSave(new HashMap<>()), ignored -> CODEC);

    public static ScrungledPatternsSave createFromScratch(long seed) {
        return at.petrak.hexcasting.common.casting.PatternRegistryManifest.createPerWorldDrawings(seed);
    }

    public static ScrungledPatternsSave createFromScratch(long seed, Set<HexSignature> normalDrawings) {
        var save = new ScrungledPatternsSave(new HashMap<>());
        save.reconcile(seed, false, normalDrawings);
        save.setDirty();
        return save;
    }

    /** Fill gaps in an existing map without replacing canonical drawings or aliases. */
    public void reconcile(long seed, boolean restoreLegacyAliases, Set<HexSignature> normalDrawings) {
        var registry = HexActions.REGISTRY;
        var reserved = new HashSet<>(normalDrawings);
        for (var holder : registry.getTagOrEmpty(LEGACY_FIXED_PER_WORLD)) {
            if (holder.is(HexTags.Actions.PER_WORLD_PATTERN)) {
                reserved.add(holder.value().prototype().getSignature());
            }
        }

        var keys = StreamSupport.stream(registry.getTagOrEmpty(HexTags.Actions.PER_WORLD_PATTERN).spliterator(), false)
            .map(Holder::unwrapKey)
            .flatMap(Optional::stream)
            .sorted(Comparator.comparing(key -> key.identifier().toString()))
            .toList();
        for (var key : keys) {
            if (reverseLookup.containsKey(key)) continue;

            var holder = registry.getOrThrow(key);
            var prototype = holder.value().prototype();
            var drawing = EulerPathFinder.findAltDrawing(prototype, seed,
                candidate -> !reserved.contains(candidate.getSignature()) && !lookup.containsKey(candidate.getSignature()));
            var signature = drawing.getSignature();
            if (reserved.contains(signature) || lookup.containsKey(signature)) {
                HexAPI.LOGGER.warn("No free world-specific drawing for {}", key.identifier());
                continue;
            }

            lookup.put(signature, new PerWorldEntry(key, drawing.getOrientation(), false));
            reverseLookup.put(key, signature);
            setDirty();
            if (restoreLegacyAliases && holder.is(LEGACY_FIXED_PER_WORLD)) {
                addFixedAlias(key, prototype, normalDrawings);
            }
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
