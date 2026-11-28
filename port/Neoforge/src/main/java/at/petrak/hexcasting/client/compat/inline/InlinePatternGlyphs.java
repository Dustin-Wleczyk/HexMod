package at.petrak.hexcasting.client.compat.inline;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.text.HexPatternText;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternMesh;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.PatternSettings;
import at.petrak.hexcasting.client.render.HexPatternLike;
import at.petrak.hexcasting.client.render.HexPatternPoints;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.PlainTextRenderable;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.joml.Matrix4fc;

import java.util.LinkedHashMap;
import java.util.Map;

/** Client-only bridge from serialized markup placeholders to native Font glyphs. */
public final class InlinePatternGlyphs {
    private static final int FIRST_CODEPOINT = 0xE000;
    private static final int LAST_CODEPOINT = 0xEFFF;
    private static final int TEXTURE_SIZE = 128;
    private static final int MAX_TEXTURES = 192;

    public static final PatternSettings INLINE_SETTINGS = new PatternSettings("inline",
        new PatternSettings.PositionSettings(1.0, 9.0, 0, 0.5,
            PatternSettings.AxisAlignment.CENTER, PatternSettings.AxisAlignment.CENTER_FIT, 4.0, 0, 0),
        PatternSettings.StrokeSettings.fromStroke(1.0),
        new PatternSettings.ZappySettings(10, 0, 0, 0,
            PatternSettings.ZappySettings.READABLE_OFFSET, 0.7f)) {
        @Override public double getOuterWidth(double scale) {
            if (scale >= 1) return 1;
            if (scale >= .75) return .75;
            if (scale >= .5) return .5;
            return .25;
        }
    };

    private record Key(HexPattern pattern, HexPatternText.Size size) {}
    private record Entry(int codepoint, HexPattern pattern, HexPatternText.Size size) {}
    private static final Map<Key, Entry> BY_PATTERN = new LinkedHashMap<>();
    private static final Map<Integer, Entry> BY_CODEPOINT = new LinkedHashMap<>();
    private static final Map<HexPattern, Texture> TEXTURES = new LinkedHashMap<>(32, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<HexPattern, Texture> eldest) {
            if (size() <= MAX_TEXTURES) return false;
            Minecraft.getInstance().getTextureManager().release(eldest.getValue().id);
            return true;
        }
    };
    private static int nextCodepoint = FIRST_CODEPOINT;
    private static int nextTextureId;

    private InlinePatternGlyphs() {}

    /** Replaces valid markers with private-use glyphs before vanilla measures or renders a text run. */
    public static String transform(String text) {
        var parts = HexPatternText.parse(text);
        if (parts.size()==1 && parts.getFirst() instanceof HexPatternText.Literal literal && literal.text().equals(text)) return text;
        StringBuilder transformed = new StringBuilder(text.length());
        for (var part : parts) {
            if (part instanceof HexPatternText.Literal literal) transformed.append(literal.text());
            else if (part instanceof HexPatternText.PatternSegment pattern) {
                int codepoint = register(pattern.pattern(), pattern.size());
                if (codepoint == -1) transformed.append(HexPatternText.markup(pattern.pattern(), pattern.size()));
                else transformed.appendCodePoint(codepoint);
            }
        }
        return transformed.toString();
    }

    public static Style interactionStyle(int codepoint,Style base){
        var entry=BY_CODEPOINT.get(codepoint);
        return entry==null?base:HexPatternText.extraStyle(entry.pattern,base);
    }
    public static net.minecraft.util.FormattedCharSink withInteraction(net.minecraft.util.FormattedCharSink downstream){
        return (index,style,codepoint)->downstream.accept(index,interactionStyle(codepoint,style),codepoint);
    }

    public static boolean isInlineCodepoint(int codepoint) { return BY_CODEPOINT.containsKey(codepoint); }

    public static BakedGlyph glyph(int codepoint) {
        Entry entry = BY_CODEPOINT.get(codepoint);
        return entry == null ? null : new InlineGlyph(entry);
    }

    public static float advance(int codepoint) {
        Entry entry = BY_CODEPOINT.get(codepoint);
        return entry == null ? -1 : metrics(entry.pattern).width * (float) entry.size.scale();
    }

    private static synchronized int register(HexPattern pattern, HexPatternText.Size size) {
        Key key = new Key(pattern, size);
        Entry found = BY_PATTERN.get(key);
        if (found != null) return found.codepoint;
        if (nextCodepoint > LAST_CODEPOINT) return -1;
        Entry entry = new Entry(nextCodepoint++, pattern, size);
        BY_PATTERN.put(key, entry);
        BY_CODEPOINT.put(entry.codepoint, entry);
        return entry.codepoint;
    }

    private record Metrics(int width, double rangeX, double rangeY, double minX, double minY) {}
    private static Metrics metrics(HexPattern pattern) {
        var points = HexPatternPoints.getStaticPoints(HexPatternLike.of(pattern), INLINE_SETTINGS, 0);
        double rangeX = Math.max(points.rangeX, 1e-6), rangeY = Math.max(points.rangeY, 1e-6);
        double baseHeight = rangeY * (4.0 / 1.5);
        int width = (int) Math.ceil(Math.min(baseHeight, 8.0) * rangeX / rangeY) + 1;
        return new Metrics(Math.max(1, width), rangeX, rangeY, 0, 0);
    }

    private record Texture(Identifier id, DynamicTexture texture) {}
    private static synchronized Texture texture(HexPattern pattern) {
        Texture existing = TEXTURES.get(pattern);
        if (existing != null) return existing;
        var mesh = new PatternMesh();
        var pose = new com.mojang.blaze3d.vertex.PoseStack();
        PatternRenderer.renderPattern(pattern, pose, INLINE_SETTINGS, PatternColors.singleStroke(0xFFFFFFFF), 0, TEXTURE_SIZE, mesh, false);
        NativeImage image = rasterize(mesh.snapshot());
        Identifier id = Identifier.fromNamespaceAndPath("hexcasting", "inline_pattern/" + nextTextureId++);
        DynamicTexture dynamic = new DynamicTexture(() -> id.toString(), image);
        Minecraft.getInstance().getTextureManager().register(id, dynamic);
        Texture created = new Texture(id, dynamic);
        TEXTURES.put(pattern, created);
        return created;
    }

    private static NativeImage rasterize(java.util.List<PatternMesh.Vertex> vertices) {
        NativeImage image = new NativeImage(TEXTURE_SIZE, TEXTURE_SIZE, true);
        if (vertices.isEmpty()) return image;
        float minX = vertices.stream().map(PatternMesh.Vertex::x).min(Float::compare).orElse(0f);
        float maxX = vertices.stream().map(PatternMesh.Vertex::x).max(Float::compare).orElse(1f);
        float minY = vertices.stream().map(PatternMesh.Vertex::y).min(Float::compare).orElse(0f);
        float maxY = vertices.stream().map(PatternMesh.Vertex::y).max(Float::compare).orElse(1f);
        float spanX = Math.max(maxX - minX, 1e-5f), spanY = Math.max(maxY - minY, 1e-5f);
        float scale = Math.min((TEXTURE_SIZE - 4f) / spanX, (TEXTURE_SIZE - 4f) / spanY);
        float offsetX = (TEXTURE_SIZE - spanX * scale) / 2f;
        float offsetY = (TEXTURE_SIZE - spanY * scale) / 2f;
        for (int i = 0; i + 2 < vertices.size(); i += 3) {
            var a = vertices.get(i); var b = vertices.get(i + 1); var c = vertices.get(i + 2);
            float ax = offsetX + (a.x() - minX) * scale, ay = offsetY + (a.y() - minY) * scale;
            float bx = offsetX + (b.x() - minX) * scale, by = offsetY + (b.y() - minY) * scale;
            float cx = offsetX + (c.x() - minX) * scale, cy = offsetY + (c.y() - minY) * scale;
            fillTriangle(image, ax, ay, bx, by, cx, cy);
        }
        return image;
    }

    private static void fillTriangle(NativeImage image, float ax, float ay, float bx, float by, float cx, float cy) {
        int x0 = Math.max(0, (int) Math.floor(Math.min(ax, Math.min(bx, cx))));
        int x1 = Math.min(TEXTURE_SIZE - 1, (int) Math.ceil(Math.max(ax, Math.max(bx, cx))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(ay, Math.min(by, cy))));
        int y1 = Math.min(TEXTURE_SIZE - 1, (int) Math.ceil(Math.max(ay, Math.max(by, cy))));
        float area = edge(ax, ay, bx, by, cx, cy);
        if (Math.abs(area) < 1e-5f) return;
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            int covered = 0;
            for (float oy : new float[]{.25f, .75f}) for (float ox : new float[]{.25f, .75f}) {
                float px = x + ox, py = y + oy;
                float w0 = edge(bx, by, cx, cy, px, py), w1 = edge(cx, cy, ax, ay, px, py), w2 = edge(ax, ay, bx, by, px, py);
                if (area < 0 ? w0 <= 0 && w1 <= 0 && w2 <= 0 : w0 >= 0 && w1 >= 0 && w2 >= 0) covered++;
            }
            if (covered > 0) image.setPixelABGR(x, y, (covered * 255 / 4) << 24 | 0x00FFFFFF);
        }
    }

    private static float edge(float ax, float ay, float bx, float by, float px, float py) {
        return (px - ax) * (by - ay) - (py - ay) * (bx - ax);
    }

    private static final class InlineGlyph implements BakedGlyph {
        private final Entry entry;
        InlineGlyph(Entry entry) { this.entry = entry; }
        @Override public GlyphInfo info() { return GlyphInfo.simple(metrics(entry.pattern).width * (float) entry.size.scale()); }
        @Override public TextRenderable.Styled createGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
            return new PatternRenderable(entry, x, y, color, shadowColor, shadowOffset, style);
        }
    }

    private static final class PatternRenderable implements PlainTextRenderable {
        private final Entry entry;
        private final float x, y;
        private final int color, shadowColor;
        private final float shadowOffset;
        private final Style style;
        private final Texture texture;
        private final float size;
        private final int width;
        PatternRenderable(Entry entry, float x, float y, int color, int shadowColor, float shadowOffset, Style style) {
            this.entry = entry; this.x = x; this.y = y; this.color = color; this.shadowColor = shadowColor; this.shadowOffset = shadowOffset;
            this.style = style; this.texture = InlinePatternGlyphs.texture(entry.pattern);
            this.size = (float) entry.size.scale(); this.width = metrics(entry.pattern).width;
        }
        @Override public float x() { return x; }
        @Override public float y() { return y; }
        @Override public int color() { return color; }
        @Override public int shadowColor() { return shadowColor; }
        @Override public float shadowOffset() { return shadowOffset; }
        @Override public Style style() { return style; }
        @Override public float width() { return width * size; }
        @Override public float height() { return 8 * size; }
        @Override public float ascent() { return 8 * size; }
        @Override public float left() { return x; }
        @Override public float right() { return x + width * size; }
        @Override public float top() { return y + 7 - 8 * size - 4 * (size - 1); }
        @Override public float bottom() { return top() + 8 * size; }
        @Override public RenderType renderType(Font.DisplayMode mode) {
            return switch (mode) {
                case SEE_THROUGH -> RenderTypes.textSeeThrough(texture.id);
                case POLYGON_OFFSET -> RenderTypes.textPolygonOffset(texture.id);
                default -> RenderTypes.text(texture.id);
            };
        }
        @Override public com.mojang.renderpearl.api.textures.GpuTextureView textureView() { return texture.texture.getTextureView(); }
        @Override public com.mojang.renderpearl.api.pipeline.RenderPipeline guiPipeline() { return renderType(Font.DisplayMode.NORMAL).pipeline(); }
        @Override public void renderSprite(Matrix4fc matrix, VertexConsumer consumer, int light, float offsetX, float offsetY, float z, int tint) {
            float x0 = x + offsetX, x1 = x0 + width * size;
            float y0 = top() + offsetY, y1 = y0 + 8 * size;
            consumer.addVertex(matrix, x0, y0, z).setColor(tint).setUv(0, 0).setLight(light);
            consumer.addVertex(matrix, x0, y1, z).setColor(tint).setUv(0, 1).setLight(light);
            consumer.addVertex(matrix, x1, y1, z).setColor(tint).setUv(1, 1).setLight(light);
            consumer.addVertex(matrix, x1, y0, z).setColor(tint).setUv(1, 0).setLight(light);
        }
    }
}
