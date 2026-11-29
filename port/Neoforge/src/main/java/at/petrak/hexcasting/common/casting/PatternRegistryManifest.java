package at.petrak.hexcasting.common.casting;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.PatternShapeMatch;
import at.petrak.hexcasting.api.casting.castables.SpecialHandler;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.math.HexAngle;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.math.HexSignature;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.api.utils.HexUtils;
import at.petrak.hexcasting.server.ScrungledPatternsSave;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.lib.hex.HexSpecialHandlers;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

// Now an internal-only class used to do final processing on the registered stuff
public class PatternRegistryManifest {
    private static volatile Map<HexSignature, ResourceKey<ActionRegistryEntry>> normalActionLookup = Map.of();

    /**
     * Process the registry!
     * <p>
     * This no longer checks any kind of per-world-pattern-ness because both this and ScrungledPatternsSave depends on
     * the other to be done first. lol lmao. It just caches signature->action for the non-per-world-pats
     * so it's an O(1) lookup.
     */
    // TODO i just realized that logically, this should not be run every time the client/server connects
    // just run it on startup, the info gathered here i think is static per world ... except for the per-worldies
    // that need to be recalced...
    //
    // Client is passed in currently for no reason, again will be required for shape-matching
    public static void processRegistry(@Nullable ServerLevel overworld) {
        var lookup = new HashMap<HexSignature, ResourceKey<ActionRegistryEntry>>();
        int perWorldActionCount = 0;

        var registry = HexActions.REGISTRY;
        for (var key : registry.registryKeySet()) {
            var entry = registry.getValue(key);
            if (entry == null)
                continue;

            if (!HexUtils.isOfTag(registry, key, HexTags.Actions.PER_WORLD_PATTERN)) {
                var signature = entry.prototype().getSignature();
                addDrawing(lookup, signature, key);
                var compatibility = OrdinaryDrawingDispatch.compatibilityDrawing(key.identifier(), signature);
                if (compatibility != null) {
                    addDrawing(lookup, compatibility, key);
                }
            } else {
                perWorldActionCount++;
            }
        }

        normalActionLookup = Map.copyOf(lookup);
        HexAPI.LOGGER.info(("We've loaded the pattern registry on the %s first! " +
            "Loaded %d regular actions, %d per-world actions, and %d special handlers").formatted(
            (overworld == null) ? "client" : "server", lookup.size(), perWorldActionCount,
            HexSpecialHandlers.REGISTRY.size()
        ));
    }

    private static void addDrawing(Map<HexSignature, ResourceKey<ActionRegistryEntry>> lookup,
                                   HexSignature signature, ResourceKey<ActionRegistryEntry> key) {
        var old = lookup.get(signature);
        if (old == null) {
            lookup.put(signature, key);
            return;
        }
        var registry = HexActions.REGISTRY;
        boolean oldFallback = HexUtils.isOfTag(registry, old, HexTags.Actions.DRAWING_FALLBACK);
        boolean newFallback = HexUtils.isOfTag(registry, key, HexTags.Actions.DRAWING_FALLBACK);
        boolean replace = OrdinaryDrawingDispatch.compare(signature, key.identifier(), newFallback,
            old.identifier(), oldFallback) < 0;
        if (oldFallback == newFallback
                && !OrdinaryDrawingDispatch.isPreferredCollision(signature, key.identifier(), old.identifier())) {
            HexAPI.LOGGER.warn("Duplicate drawing {} for {} and {}. Selected {}.",
                signature, old.identifier(), key.identifier(), (replace ? key : old).identifier());
        }
        if (replace) {
            lookup.put(signature, key);
        }
    }

    public static void reconcilePerWorldDrawings(ServerLevel overworld, boolean existingWorld) {
        ScrungledPatternsSave.open(overworld).reconcile(overworld.getSeed(), existingWorld, normalActionLookup.keySet());
    }

    public static ScrungledPatternsSave createPerWorldDrawings(long seed) {
        return ScrungledPatternsSave.createFromScratch(seed, normalActionLookup.keySet());
    }

    /**
     * Try to match this pattern to a special handler. If one is found, return both the handler and its key.
     */
    @Nullable
    public static Pair<SpecialHandler, ResourceKey<SpecialHandler.Factory<?>>> matchPatternToSpecialHandler(HexPattern pat, CastingEnvironment environment) {
        var registry = HexSpecialHandlers.REGISTRY;
        for (var key : registry.registryKeySet()) {
            var factory = registry.getValue(key);
            if (factory == null)
                continue;
            var handler = factory.tryMatch(pat,environment);
            if (handler != null) {
                return Pair.of(handler, key);
            }
        }
        return null;
    }

    /**
     * Try to match this pattern to an action, whether via a normal pattern, a per-world pattern, or the machinations
     * of a special handler. Will never attempt to check alternate stroke orders, which always throws.
    */
    public static PatternShapeMatch matchPattern(HexPattern pat, CastingEnvironment environment) {
        // I am PURPOSELY checking normal actions before special handlers
        // This way we don't get a repeat of the phial number literal incident
        var sig = pat.getSignature();
        var key = normalActionLookup.get(sig);
        if (key != null) {
            return new PatternShapeMatch.Normal(key);
        }

        // Look it up in the world?
        var perWorldPatterns = ScrungledPatternsSave.open(environment.getWorld().getServer().overworld());
        var entry = perWorldPatterns.lookup(pat.getSignature());
        if (entry != null) {
            return new PatternShapeMatch.PerWorld(entry.key(), true);
        }

        var shMatch = matchPatternToSpecialHandler(pat, environment);
        if (shMatch != null) {
            return new PatternShapeMatch.Special(shMatch.getSecond(), shMatch.getFirst());
        }

        return new PatternShapeMatch.Nothing();
    }

    @Nullable
    public static HexPattern getCanonicalStrokesPerWorld(ResourceKey<ActionRegistryEntry> key, ServerLevel overworld) {
        var perWorldPatterns = ScrungledPatternsSave.open(overworld);

        var pair = perWorldPatterns.lookupReverse(key);
        if (pair == null) return null;

        var sig = pair.getFirst();
        var entry = pair.getSecond();
        return new HexPattern(entry.canonicalStartDir(), sig);
    }
}
