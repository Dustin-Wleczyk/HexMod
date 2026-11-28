package at.petrak.hexcasting.compat.paucal;

import java.util.UUID;

/**
 * Optional, reflection-only bridge for the contributor palette Paucal exposes to Hex Casting.
 *
 * <p>This is an internal compatibility adapter, not a replacement Paucal API. Hex Casting does
 * not declare, bundle, or impersonate Paucal; when Paucal is absent or its optional API is
 * unavailable, callers should use their normal deterministic fallback.</p>
 */
public final class PaucalContributorPaletteCompat {
    private PaucalContributorPaletteCompat() {}

    /** Returns the contributor's Hex Casting palette, or {@code null} when it is unavailable. */
    public static int[] findColors(UUID owner) {
        try {
            var manifest = Class.forName("at.petrak.paucal.xplat.common.ContributorsManifest");
            var contributor = manifest.getMethod("getContributor", UUID.class).invoke(null, owner);
            if (contributor == null) return null;

            var values = contributor.getClass().getMethod("otherVals").invoke(contributor);
            var json = values.getClass().getMethod("getAsJsonArray", String.class)
                .invoke(values, "hexcasting:colorizer");
            if (!(json instanceof com.google.gson.JsonArray array) || array.isEmpty()) return null;

            var colors = new int[array.size()];
            for (int i = 0; i < colors.length; i++) {
                var value = array.get(i);
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) return null;
                colors[i] = value.getAsInt() | 0xff000000;
            }
            return colors;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            return null;
        }
    }
}
