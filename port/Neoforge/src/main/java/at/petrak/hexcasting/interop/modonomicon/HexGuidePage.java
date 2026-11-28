package at.petrak.hexcasting.interop.modonomicon;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.casting.math.HexSignature;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.RenderedBookTextHolder;
import com.klikli_dev.modonomicon.client.gui.book.markdown.BookTextRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.BookNoneCondition;
import com.klikli_dev.modonomicon.book.page.BookTextPage;
import com.klikli_dev.modonomicon.data.BookPageType;
import com.klikli_dev.modonomicon.registry.BookPageTypeRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

final class HexGuidePage extends BookTextPage {
    private static final Pattern KEY = Pattern.compile("⟦key:([a-z_.]+)⟧");

    enum Kind {
        PATTERN, MANUAL_PATTERN, MANUAL_PATTERN_NOSIG, BRAINSWEEP, CRAFTING_MULTI, SPOTLIGHT_CYCLE, FORMATTED_TEXT;

        final Identifier id = HexAPI.modLoc(name().toLowerCase(Locale.ROOT));
        BookPageType<HexGuidePage> type;
    }

    record Stroke(HexDir direction, String signature) {
        static final Codec<Stroke> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.xmap(HexDir::valueOf, HexDir::name).fieldOf("startdir").forGetter(Stroke::direction),
            Codec.STRING.fieldOf("signature").forGetter(Stroke::signature)
        ).apply(instance, Stroke::new));

        HexPattern pattern() {
            return new HexPattern(direction, HexSignature.fromAnglesStringUnchecked(signature));
        }
    }

    record Data(String id, BookTextHolder text, BookTextHolder title, BookTextHolder input, BookTextHolder output,
                Optional<Identifier> action, List<Stroke> strokes, boolean strokeOrder, double size,
                Optional<Identifier> recipe, List<Identifier> alternatives, List<ItemStackTemplate> items,
                BookCondition condition) {
        static final BookTextHolder EMPTY = new BookTextHolder("");
        static final Codec<List<Stroke>> STROKES = Codec.either(Stroke.CODEC.listOf(), Stroke.CODEC)
            .xmap(value -> value.map(list -> list, List::of), com.mojang.datafixers.util.Either::left);

        static final MapCodec<Data> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(Data::id),
            BookTextHolder.CODEC.optionalFieldOf("text", EMPTY).forGetter(Data::text),
            BookTextHolder.CODEC.optionalFieldOf("title", EMPTY).forGetter(Data::title),
            BookTextHolder.CODEC.optionalFieldOf("input", EMPTY).forGetter(Data::input),
            BookTextHolder.CODEC.optionalFieldOf("output", EMPTY).forGetter(Data::output),
            Identifier.CODEC.optionalFieldOf("op_id").forGetter(Data::action),
            STROKES.optionalFieldOf("patterns", List.of()).forGetter(Data::strokes),
            Codec.BOOL.optionalFieldOf("stroke_order", true).forGetter(Data::strokeOrder),
            Codec.doubleRange(0.1, 100.0).optionalFieldOf("hex_size", 8.0).forGetter(Data::size),
            Identifier.CODEC.optionalFieldOf("recipe").forGetter(Data::recipe),
            Identifier.CODEC.listOf().optionalFieldOf("recipes", List.of()).forGetter(Data::alternatives),
            ItemStackTemplate.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Data::items),
            BookCondition.CODEC.optionalFieldOf("condition", new BookNoneCondition()).forGetter(Data::condition)
        ).apply(instance, Data::new));
    }

    final Kind kind;
    final Data data;

    private HexGuidePage(Kind kind, Data data) {
        super(data.title(), data.text(), true, false, data.id(), data.condition());
        this.kind = kind;
        this.data = data;
    }

    static void register() {
        for (Kind kind : Kind.values()) {
            var codec = Data.CODEC.xmap(data -> new HexGuidePage(kind, data), page -> page.data);
            kind.type = BookPageTypeRegistry.register(kind.id, codec, ByteBufCodecs.fromCodecWithRegistries(codec.codec()));
        }
    }

    @Override
    public void prerenderMarkdown(BookTextRenderer renderer) {
        super.prerenderMarkdown(renderer);
        if (kind != Kind.FORMATTED_TEXT) return;
        var converted = renderer.render(data.text().getString()).stream().map(block -> {
            var component = Component.empty();
            block.visit((style, literal) -> {
                var matcher = KEY.matcher(literal);
                int end = 0;
                while (matcher.find()) {
                    component.append(Component.literal(literal.substring(end, matcher.start())).withStyle(style));
                    var key = matcher.group(1);
                    var keyLabel = key.equals("escape") ? Component.translatable("key.keyboard.escape")
                        : Component.keybind("key." + key);
                    component.append(keyLabel.withStyle(style));
                    end = matcher.end();
                }
                component.append(Component.literal(literal.substring(end)).withStyle(style));
                return Optional.empty();
            }, Style.EMPTY);
            return component;
        }).toList();
        this.text = new RenderedBookTextHolder(data.text(), converted);
    }

    @Override
    public BookPageType<?> type() {
        return kind.type;
    }
}
