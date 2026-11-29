package at.petrak.hexcasting.common.casting;

import at.petrak.hexcasting.api.casting.math.HexSignature;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

final class OrdinaryDrawingDispatch {
    private static final Map<HexSignature, List<Identifier>> PREFERENCES = Map.ofEntries(
        preference("eeewdw", "hexgloop:conjure_tasty_treat", "hexical:conjure_gummy"),
        preference("aaqqadaqwqa", "hexpose:enchantment_compatibility", "hexical:absorb_arm"),
        preference("waaqqqqqe", "hexgloop:read_pendant", "lapisworks:read_necklace"),
        preference("wadeeeeeq", "hexgloop:write_pendant", "lapisworks:write_necklace", "complexhex:acosh"),
        preference("qqqqqeqeeeee", "hexcasting:compare_block/lenient", "lapisworks:equiv_block"),
        preference("qwaeawqaqded", "ephemera:getstacksizedeep", "hexgloop:torty_get_type"),
        preference("wdwaw", "hexcasting:type_not_equals", "hextweaks:itter"),
        preference("qwawqwadadwewdwe", "hexcasting:compare_block/strict", "lapisworks:equal_block")
    );

    private static final Map<Identifier, HexSignature> ALTERNATES = Map.ofEntries(
        alternate("hexical:conjure_gummy", "eeewdww"),
        alternate("hexical:absorb_arm", "aaqqadaqwqad"),
        alternate("lapisworks:read_necklace", "waaqqqqqeww"),
        alternate("lapisworks:write_necklace", "wadeeeeeqww"),
        alternate("complexhex:acosh", "wadeeeeeqw"),
        alternate("hexgloop:torty_get_type", "qwaeawqaqdedw"),
        alternate("hextweaks:itter", "wdwaww")
    );

    private static Map.Entry<HexSignature, List<Identifier>> preference(String drawing, String... actions) {
        return Map.entry(HexSignature.fromAnglesStringUnchecked(drawing),
            List.of(actions).stream().map(Identifier::parse).toList());
    }

    private static Map.Entry<Identifier, HexSignature> alternate(String action, String drawing) {
        return Map.entry(Identifier.parse(action), HexSignature.fromAnglesStringUnchecked(drawing));
    }

    static int compare(HexSignature drawing, Identifier left, boolean leftFallback,
                       Identifier right, boolean rightFallback) {
        int fallback = Boolean.compare(leftFallback, rightFallback);
        if (fallback != 0) {
            return fallback;
        }
        int explicit = Integer.compare(rank(drawing, left), rank(drawing, right));
        return explicit != 0 ? explicit : left.toString().compareTo(right.toString());
    }

    private static int rank(HexSignature drawing, Identifier action) {
        int index = PREFERENCES.getOrDefault(drawing, List.of()).indexOf(action);
        return index < 0 ? Integer.MAX_VALUE : index;
    }

    static boolean isPreferredCollision(HexSignature drawing, Identifier left, Identifier right) {
        var preferences = PREFERENCES.getOrDefault(drawing, List.of());
        return preferences.contains(left) && preferences.contains(right);
    }

    @Nullable
    static HexSignature compatibilityDrawing(Identifier action, HexSignature prototype) {
        var alternate = ALTERNATES.get(action);
        if (alternate == null) {
            return null;
        }
        for (var entry : PREFERENCES.entrySet()) {
            var legacy = entry.getKey();
            if (entry.getValue().contains(action)) {
                if (legacy.equals(prototype)) {
                    return alternate;
                }
                if (alternate.equals(prototype)) {
                    return legacy;
                }
                break;
            }
        }
        return null;
    }
}
