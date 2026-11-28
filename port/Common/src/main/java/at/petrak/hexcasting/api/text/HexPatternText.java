package at.petrak.hexcasting.api.text;

import at.petrak.hexcasting.api.casting.CastingRegistries;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.PatternShapeMatch;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Server-safe factory and parser for Hex Casting's serializable inline pattern chat format. */
public final class HexPatternText {
    public static final Codec<HexPattern> CODEC = HexPattern.CODEC;
    private static final Pattern MARKUP = Pattern.compile(
        "(?i)(\\\\)?(?:HexPattern)?[<(\\[{]\\s*([a-zA-Z_-]+)(?:\\s*([,!+:; ])\\s*([aqwedsAQWEDS]+)?)?\\s*[>)\\]}]"
    );

    private HexPatternText() {}

    public enum Size {
        NORMAL(1.0), LARGE(1.5), HUGE(2.0);
        private final double scale;
        Size(double scale) { this.scale = scale; }
        public double scale() { return scale; }
    }

    public sealed interface Segment permits Literal, PatternSegment {}
    public record Literal(String text) implements Segment {}
    public record PatternSegment(HexPattern pattern, Size size) implements Segment {}

    /** Creates serializable text that the Hex Casting client renders as an inline pattern glyph. */
    public static Component component(HexPattern pattern) { return component(pattern, Size.NORMAL); }

    /** Creates a larger inline pattern glyph while preserving the original + and ! size modifiers. */
    public static Component component(HexPattern pattern, Size size) {
        var component = Component.literal(markup(pattern, size));
        return component.withStyle(style -> extraStyle(pattern, style));
    }

    /** Creates renderable text without adding hover/click behavior; useful in compact item-name contexts. */
    public static Component plainComponent(HexPattern pattern) {
        return Component.literal(markup(pattern));
    }

    /** Canonical textual representation; safe to send, store, and serialize as an ordinary component. */
    public static String markup(HexPattern pattern) { return markup(pattern, Size.NORMAL); }

    public static String markup(HexPattern pattern, Size size) {
        String modifier = switch (size) { case NORMAL -> ";"; case LARGE -> "!"; case HUGE -> "+"; };
        return "HexPattern<" + pattern.getOrientation().name().toLowerCase(Locale.ROOT) + modifier
            + pattern.getSignature().toAnglesString() + ">";
    }

    /** Parses supported Inline-compatible markers and leaves invalid or unknown markup as literal text. */
    public static void visitMarkerRanges(String text, java.util.function.BiConsumer<Integer,Integer> consumer) {
        var matcher=MARKUP.matcher(text);
        while(matcher.find())consumer.accept(matcher.start(),matcher.end());
    }

    public static List<Segment> parse(String text) {
        if (text.isEmpty()) return List.of(new Literal(""));
        List<Segment> result = new ArrayList<>();
        Matcher matcher = MARKUP.matcher(text);
        int cursor = 0;
        StringBuilder literal = new StringBuilder();
        while (matcher.find()) {
            if (matcher.start() < cursor) continue;
            literal.append(text, cursor, matcher.start());
            String raw = matcher.group();
            boolean escaped = matcher.group(1) != null;
            HexDir direction = direction(matcher.group(2));
            if (escaped || direction == null) {
                literal.append(escaped ? raw.substring(1) : raw);
            } else {
                try {
                    HexPattern pattern = HexPattern.fromAngleString(
                        Optional.ofNullable(matcher.group(4)).orElse("").toLowerCase(Locale.ROOT), direction, false);
                    if (literal.length() > 0) {
                        result.add(new Literal(literal.toString()));
                        literal.setLength(0);
                    }
                    Size size = "!".equals(matcher.group(3)) ? Size.LARGE
                        : "+".equals(matcher.group(3)) ? Size.HUGE : Size.NORMAL;
                    result.add(new PatternSegment(pattern, size));
                } catch (RuntimeException malformed) {
                    literal.append(raw);
                }
            }
            cursor = matcher.end();
        }
        literal.append(text, cursor, text.length());
        if (literal.length() > 0) result.add(new Literal(literal.toString()));
        return List.copyOf(result);
    }

    /** Decodes a marker only when it contains exactly one valid pattern and no surrounding text. */
    public static Optional<PatternSegment> decode(String marker) {
        List<Segment> parts = parse(marker);
        return parts.size() == 1 && parts.getFirst() instanceof PatternSegment pattern
            ? Optional.of(pattern) : Optional.empty();
    }

    /** Adds the original scroll hover and copy-to-clipboard interaction to a style. */
    public static net.minecraft.network.chat.Style extraStyle(HexPattern pattern, net.minecraft.network.chat.Style style) {
        ItemStack scroll = HexAPI.instance().patternHoverScroll(pattern);
        scroll.set(DataComponents.ITEM_NAME, patternName(pattern).copy().withStyle(ChatFormatting.WHITE));
        return style.withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplateCompat.fromStack(scroll)))
            .withClickEvent(new ClickEvent.CopyToClipboard(pattern.toString()));
    }

    private static Component patternName(HexPattern pattern) {
        try {
            var match = CastingRegistries.active().match(pattern, null);
            if (match instanceof PatternShapeMatch.Normal normal) return HexAPI.instance().getActionI18n(normal.key, false);
            if (match instanceof PatternShapeMatch.Special special) return HexAPI.instance().getSpecialHandlerI18n(special.key);
        } catch (RuntimeException ignored) { /* Unregistered patterns use their readable orientation/signature. */ }
        return PatternIota.displayNonInline(pattern);
    }

    private static HexDir direction(String value) {
        return switch (value.toLowerCase(Locale.ROOT).replace("_", "").strip()) {
            case "nw", "northwest" -> HexDir.NORTH_WEST;
            case "w", "west" -> HexDir.WEST;
            case "sw", "southwest" -> HexDir.SOUTH_WEST;
            case "se", "southeast" -> HexDir.SOUTH_EAST;
            case "e", "east" -> HexDir.EAST;
            case "ne", "northeast" -> HexDir.NORTH_EAST;
            default -> null;
        };
    }

    /* Keeps common API bytecode free of client renderer types; the runtime class is Minecraft's component payload. */
    private static final class ItemStackTemplateCompat {
        static net.minecraft.world.item.ItemStackTemplate fromStack(ItemStack stack) {
            return net.minecraft.world.item.ItemStackTemplate.fromStack(stack);
        }
    }
}
