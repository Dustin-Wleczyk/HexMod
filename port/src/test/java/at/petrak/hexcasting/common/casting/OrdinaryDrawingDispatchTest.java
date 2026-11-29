package at.petrak.hexcasting.common.casting;

import at.petrak.hexcasting.api.casting.math.HexSignature;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrdinaryDrawingDispatchTest {
    @Test
    void prefersTheApprovedActionsRegardlessOfRegistrationOrder() {
        assertWinner("eeewdw", "hexgloop:conjure_tasty_treat", "hexical:conjure_gummy");
        assertWinner("aaqqadaqwqa", "hexpose:enchantment_compatibility", "hexical:absorb_arm");
        assertWinner("waaqqqqqe", "hexgloop:read_pendant", "lapisworks:read_necklace");
        assertWinner("wadeeeeeq", "hexgloop:write_pendant", "lapisworks:write_necklace", "complexhex:acosh");
        assertWinner("wadeeeeeq", "lapisworks:write_necklace", "complexhex:acosh");
        assertWinner("qqqqqeqeeeee", "hexcasting:compare_block/lenient", "lapisworks:equiv_block");
        assertWinner("qwaeawqaqded", "ephemera:getstacksizedeep", "hexgloop:torty_get_type");
        assertWinner("wdwaw", "hexcasting:type_not_equals", "hextweaks:itter");
        assertWinner("qwawqwadadwewdwe", "hexcasting:compare_block/strict", "lapisworks:equal_block");
    }

    @Test
    void preservesTagPriorityAndOrdersUnlistedTiesByIdentifier() {
        assertTrue(OrdinaryDrawingDispatch.compare(signature("ddew"),
            Identifier.parse("hexpose:get_media"), false,
            Identifier.parse("mediaworks:get_entity_media"), true) < 0);
        assertWinner("w", "other:alpha", "other:zed");
    }

    @Test
    void recognizesBothPublishedAndNewProviderPrototypes() {
        var id = Identifier.parse("lapisworks:write_necklace");
        assertEquals(signature("wadeeeeeqww"), OrdinaryDrawingDispatch.compatibilityDrawing(id, signature("wadeeeeeq")));
        assertEquals(signature("wadeeeeeq"), OrdinaryDrawingDispatch.compatibilityDrawing(id, signature("wadeeeeeqww")));
        assertNull(OrdinaryDrawingDispatch.compatibilityDrawing(id, signature("q")));
        assertNull(OrdinaryDrawingDispatch.compatibilityDrawing(Identifier.parse("other:writer"), signature("wadeeeeeq")));
    }

    private static void assertWinner(String drawing, String expected, String... other) {
        var candidates = new ArrayList<>(List.of(other));
        candidates.add(expected);
        for (int seed = 0; seed < 20; seed++) {
            Collections.shuffle(candidates, new Random(seed));
            var expectedId = Identifier.parse(expected);
            var winner = candidates.stream().map(Identifier::parse)
                .min((left, right) -> OrdinaryDrawingDispatch.compare(signature(drawing), left, false, right, false))
                .orElseThrow();
            assertEquals(expectedId, winner);
        }
    }

    private static HexSignature signature(String drawing) {
        return HexSignature.fromAnglesStringUnchecked(drawing);
    }
}
