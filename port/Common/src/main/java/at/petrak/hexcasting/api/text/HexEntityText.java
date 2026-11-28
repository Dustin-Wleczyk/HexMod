package at.petrak.hexcasting.api.text;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.UUID;

/** Server-safe factories and serialization for Inline-style player and entity chat previews. */
public final class HexEntityText {
    private static final Pattern MARKER = Pattern.compile(
        "Hex(Player|Entity)\\[([A-Za-z0-9_:/.-]+)]|" +
            "(\\\\)?\\[(?i:(entity|face))([:;,!+])([A-Za-z0-9_./:-]+)]"
    );

    private HexEntityText() {}

    public sealed interface Segment permits Literal, Player, Entity {}
    public record Literal(String text) implements Segment {}
    public record Player(ResolvableProfile profile, float scale) implements Segment {
        public Player(ResolvableProfile profile) { this(profile, 1f); }
    }
    public record Entity(Identifier typeId, float scale) implements Segment {
        public Entity(Identifier typeId) { this(typeId, 1f); }
    }

    /** A serializable player preview. The profile is encoded with Minecraft's component codec. */
    public static Component player(ResolvableProfile profile) {
        String json = ResolvableProfile.CODEC.encodeStart(JsonOps.INSTANCE, profile).getOrThrow().toString();
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, profile);
        return Component.literal("HexPlayer[" + payload + "]")
            .withStyle(style -> style.withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplateCompat.fromStack(head))));
    }

    /** A serializable entity-type preview. */
    public static Component entity(EntityType<?> type) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return Component.literal("HexEntity[" + id + "]")
            .withStyle(style -> style.withHoverEvent(new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(
                type, UUID.nameUUIDFromBytes(("hexcasting:inline:" + id).getBytes(StandardCharsets.UTF_8)), type.getDescription()))));
    }

    public static String playerMarkup(ResolvableProfile profile) {
        return player(profile).getString();
    }

    public static String entityMarkup(EntityType<?> type) {
        return entity(type).getString();
    }

    /** Parse valid native markers and preserve malformed or unavailable payloads as ordinary text. */
    public static void visitMarkerRanges(String text, java.util.function.BiConsumer<Integer,Integer> consumer) {
        var matcher=MARKER.matcher(text);
        while(matcher.find())consumer.accept(matcher.start(),matcher.end());
    }

    public static List<Segment> parse(String text) {
        if (text.isEmpty()) return List.of(new Literal(""));
        List<Segment> result = new ArrayList<>();
        Matcher matcher = MARKER.matcher(text);
        int cursor = 0;
        StringBuilder literal = new StringBuilder();
        while (matcher.find()) {
            literal.append(text, cursor, matcher.start());
            String kind = matcher.group(1), payload = matcher.group(2);
            Segment parsed;
            if (kind != null) {
                parsed = decode(kind, payload).orElse(null);
            } else if (matcher.group(3) != null) {
                // Inline's backslash escape quotes the complete [namespace:value] expression.
                literal.append(text, matcher.start() + 1, matcher.end());
                cursor = matcher.end();
                continue;
            } else {
                parsed = decodeLegacy(matcher.group(4), matcher.group(5), matcher.group(6)).orElse(null);
            }
            if (parsed == null) {
                literal.append(matcher.group());
            } else {
                if (!literal.isEmpty()) {
                    result.add(new Literal(literal.toString()));
                    literal.setLength(0);
                }
                result.add(parsed);
            }
            cursor = matcher.end();
        }
        literal.append(text, cursor, text.length());
        if (!literal.isEmpty()) result.add(new Literal(literal.toString()));
        return List.copyOf(result);
    }

    /** Decode the original Inline [entity:id] and [face:name-or-uuid] matcher formats. */
    private static Optional<Segment> decodeLegacy(String kind, String separator, String payload) {
        try {
            float scale = switch (separator) {
                case "!" -> 1.5f;
                case "+" -> 2f;
                case "," -> 0.75f;
                default -> 1f;
            };
            if (kind.equalsIgnoreCase("entity")) {
                Identifier id = Identifier.tryParse(payload.toLowerCase(java.util.Locale.ROOT));
                if (id == null || BuiltInRegistries.ENTITY_TYPE.getOptional(id).isEmpty()) return Optional.empty();
                return Optional.of(new Entity(id, scale));
            }
            if (kind.equalsIgnoreCase("face")) {
                ResolvableProfile profile;
                try { profile = ResolvableProfile.createUnresolved(UUID.fromString(payload)); }
                catch (IllegalArgumentException notUuid) {
                    if (payload.length() > 16 || !payload.matches("[A-Za-z0-9_]{1,16}")) return Optional.empty();
                    profile = ResolvableProfile.createUnresolved(payload);
                }
                return Optional.of(new Player(profile, scale));
            }
        } catch (RuntimeException ignored) {
            // Keep invalid legacy markup as ordinary text.
        }
        return Optional.empty();
    }

    public static Optional<Segment> decode(String kind, String payload) {
        try {
            if (kind.equals("Player")) {
                String json = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
                var value = JsonParser.parseString(json);
                return ResolvableProfile.CODEC.parse(JsonOps.INSTANCE, value).result().map(Player::new);
            }
            if (kind.equals("Entity")) {
                Identifier id = Identifier.tryParse(payload);
                if (id == null || BuiltInRegistries.ENTITY_TYPE.getOptional(id).isEmpty()) return Optional.empty();
                return Optional.of(new Entity(id));
            }
        } catch (RuntimeException ignored) {
            // Invalid payloads remain literal text; receiving chat must never fail on bad markers.
        }
        return Optional.empty();
    }

    private static final class ItemStackTemplateCompat {
        static net.minecraft.world.item.ItemStackTemplate fromStack(ItemStack stack) {
            return net.minecraft.world.item.ItemStackTemplate.fromStack(stack);
        }
    }
}
