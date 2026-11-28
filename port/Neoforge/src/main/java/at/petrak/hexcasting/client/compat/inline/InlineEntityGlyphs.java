package at.petrak.hexcasting.client.compat.inline;

import at.petrak.hexcasting.api.text.HexEntityText;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.PlainTextRenderable;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix4fc;

import java.util.LinkedHashMap;
import java.util.Map;

/** Marker registry and measured placeholders for chat previews submitted through the GUI PIP renderer. */
public final class InlineEntityGlyphs {
    private static final int FIRST_CODEPOINT = 0xF000;
    private static final int LAST_CODEPOINT = 0xF8FF;
    private static final Map<Integer, HexEntityText.Segment> ENTRIES = new LinkedHashMap<>();
    private static int nextCodepoint = FIRST_CODEPOINT;
    private static final Map<Identifier, Entity> ENTITY_PREVIEWS = new LinkedHashMap<>();
    private static final Identifier PLACEHOLDER_TEXTURE = Identifier.fromNamespaceAndPath("hexcasting", "textures/entity/white.png");

    private InlineEntityGlyphs() {}

    public static String transform(String text) {
        var parts = HexEntityText.parse(text);
        if (parts.size()==1 && parts.getFirst() instanceof HexEntityText.Literal literal && literal.text().equals(text)) return text;
        StringBuilder result = new StringBuilder(text.length());
        for (var part : parts) {
            if (part instanceof HexEntityText.Literal literal) result.append(literal.text());
            else {
                int codepoint = register(part);
                if (codepoint < 0) {
                    if (part instanceof HexEntityText.Player player) result.append(HexEntityText.playerMarkup(player.profile()));
                    else if (part instanceof HexEntityText.Entity entity) {
                        result.append("HexEntity[").append(entity.typeId()).append(']');
                    }
                } else result.appendCodePoint(codepoint);
            }
        }
        return result.toString();
    }

    private static synchronized int register(HexEntityText.Segment segment) {
        for (var entry : ENTRIES.entrySet()) if (entry.getValue().equals(segment)) return entry.getKey();
        if (nextCodepoint > LAST_CODEPOINT) return -1;
        int result = nextCodepoint++;
        ENTRIES.put(result, segment);
        return result;
    }

    public static synchronized HexEntityText.Segment entry(int codepoint) { return ENTRIES.get(codepoint); }

    /** Keeps the original matcher's entity tooltip behavior on legacy plain-text markup. */
    public static FormattedCharSink withHover(FormattedCharSink downstream) {
        return (index, style, codepoint) -> {
            HexEntityText.Segment data = entry(codepoint);
            if (data instanceof HexEntityText.Player player) {
                style = style.withHoverEvent(HexEntityText.player(player.profile()).getStyle().getHoverEvent());
            } else if (data instanceof HexEntityText.Entity entity) {
                var type = BuiltInRegistries.ENTITY_TYPE.getOptional(entity.typeId()).orElse(null);
                if (type != null) style = style.withHoverEvent(HexEntityText.entity(type).getStyle().getHoverEvent());
            }
            return downstream.accept(index, style, codepoint);
        };
    }

    public static BakedGlyph glyph(int codepoint) {
        HexEntityText.Segment data = entry(codepoint);
        if (data == null) return null;
        float width = data instanceof HexEntityText.Player player ? 8 * player.scale() : entityWidth((HexEntityText.Entity) data);
        return new BakedGlyph() {
            @Override public GlyphInfo info() { return GlyphInfo.simple(width); }
            @Override public TextRenderable.Styled createGlyph(float x, float y, int color, int shadowColor, Style style,
                                                                float boldOffset, float shadowOffset) {
                return new Placeholder(x, y, style, width, shadowOffset);
            }
        };
    }

    public static float advance(int codepoint) {
        HexEntityText.Segment data = entry(codepoint);
        if (data == null) return -1;
        return data instanceof HexEntityText.Player player ? 8 * player.scale() : entityWidth((HexEntityText.Entity) data);
    }

    /** Adds native GUI picture-in-picture previews after the text run has established its glyph positions. */
    public static void submitPreviews(GuiGraphicsExtractor graphics, Font font,
                                      net.minecraft.util.FormattedCharSequence text, int x, int y) {
        submitPreviews(graphics,font,text,x,y,-1);
    }

    public static void submitPreviews(GuiGraphicsExtractor graphics, Font font,
                                      net.minecraft.util.FormattedCharSequence text, int x, int y, int color) {
        if ((color >>> 24) == 0) return;
        float[] cursor = {0};
        text.accept((index, style, codepoint) -> {
            HexEntityText.Segment entry = entry(codepoint);
            if (entry instanceof HexEntityText.Player player) {
                submitFace(graphics,player,x+Math.round(cursor[0]),y-Math.round(player.scale()),color);
            } else if (entry instanceof HexEntityText.Entity entity) {
                submitEntity(graphics, entity, x + Math.round(cursor[0]), y - Math.round(entity.scale()),
                    Math.max(1, Math.round(advance(codepoint))),color);
            }
            cursor[0] += font.width(net.minecraft.network.chat.Component.literal(
                new String(Character.toChars(codepoint))).withStyle(style));
            return true;
        });
    }

    /** Original inset face and full-size hat, using the native skin cache and texture pipeline. */
    private static void submitFace(GuiGraphicsExtractor graphics, HexEntityText.Player data, int x, int y, int color) {
        var skin=Minecraft.getInstance().playerSkinRenderCache().getOrDefault(data.profile()).playerSkin();
        var texture=skin.body().texturePath();
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(x,y);
            graphics.pose().scale(data.scale(),data.scale());
            graphics.pose().pushMatrix();
            try {
                graphics.pose().translate(.25f,.25f);
                graphics.pose().scale(8f/8.5f,8f/8.5f);
                net.minecraft.client.gui.components.PlayerFaceExtractor.extractRenderState(graphics,texture,0,0,8,false,false,color);
            } finally {graphics.pose().popMatrix();}
            graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,texture,0,0,40f,8f,8,8,8,8,64,64,color);
        } finally {graphics.pose().popMatrix();}
    }

    private static void submitEntity(GuiGraphicsExtractor graphics, HexEntityText.Entity data, int x, int y, int width, int color) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null) return;
        Entity entity;
        synchronized (ENTITY_PREVIEWS) {
            entity = ENTITY_PREVIEWS.get(data.typeId());
            if (entity == null || entity.level() != level) {
                var type = BuiltInRegistries.ENTITY_TYPE.getOptional(data.typeId()).orElse(null);
                if (type == null) return;
                try { entity = type.create(level, EntitySpawnReason.COMMAND); }
                catch (RuntimeException unavailable) { return; }
                if (entity == null) return;
                at.petrak.hexcasting.client.render.ClientPreviewEntityIds.assign(entity);
                ENTITY_PREVIEWS.put(data.typeId(), entity);
                while (ENTITY_PREVIEWS.size() > 96) ENTITY_PREVIEWS.remove(ENTITY_PREVIEWS.keySet().iterator().next());
            }
        }
        try {
            EntityRenderState state = minecraft.getEntityRenderDispatcher().extractEntity(entity, 1.0f);
            state.shadowPieces.clear();
            state.outlineColor = 0;
            float height = Math.max(state.boundingBoxHeight, 0.1f);
            var facing = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(15));
            var start=graphics.pose().transformPosition(x,y,new org.joml.Vector2f());
            var end=graphics.pose().transformPosition(x+width,y+Math.max(1,Math.round(8*data.scale())),new org.joml.Vector2f());
            float poseScale=(float)Math.hypot(graphics.pose().m00(),graphics.pose().m01());
            InlinePreviewOpacity.submit(color,()->graphics.entity(state, 8*data.scale()/height*poseScale, new Vector3f(0, height * 0.5f, 0), facing, new Quaternionf(),
                Math.round(start.x),Math.round(start.y),Math.round(end.x),Math.round(end.y)));
        } catch (RuntimeException unavailable) {
            // A mod entity can lack a preview renderer; keep its marker's reserved text width and continue chat.
        }
    }

    private static float entityWidth(HexEntityText.Entity data) {
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(data.typeId()).orElse(null);
        if (type == null) return 8;
        var dimensions = type.getDimensions();
        float height = dimensions.height();
        if (height <= 0) return 8;
        double rot = Math.toRadians(15);
        double projectedWidth = dimensions.width() * (Math.cos(rot) + Math.sin(rot));
        return (float) Math.max(1, Math.ceil(projectedWidth * 8 / height) + 1) * data.scale();
    }

    private static final class Placeholder implements PlainTextRenderable {
        private final float x, y, width, shadowOffset;
        private final Style style;
        Placeholder(float x, float y, Style style, float width, float shadowOffset) {
            this.x = x; this.y = y; this.style = style; this.width = width; this.shadowOffset = shadowOffset;
        }
        @Override public float x() { return x; }
        @Override public float y() { return y; }
        @Override public int color() { return 0; }
        @Override public int shadowColor() { return 0; }
        @Override public float shadowOffset() { return shadowOffset; }
        @Override public Style style() { return style; }
        @Override public float width() { return width; }
        @Override public float height() { return 8; }
        @Override public float ascent() { return 8; }
        @Override public float left() { return x; }
        @Override public float right() { return x + width; }
        @Override public float top() { return y - 1; }
        @Override public float bottom() { return y + 7; }
        @Override public RenderType renderType(Font.DisplayMode mode) {
            return switch (mode) {
                case SEE_THROUGH -> RenderTypes.textSeeThrough(PLACEHOLDER_TEXTURE);
                case POLYGON_OFFSET -> RenderTypes.textPolygonOffset(PLACEHOLDER_TEXTURE);
                default -> RenderTypes.text(PLACEHOLDER_TEXTURE);
            };
        }
        @Override public com.mojang.renderpearl.api.textures.GpuTextureView textureView() {
            return Minecraft.getInstance().getTextureManager().getTexture(PLACEHOLDER_TEXTURE).getTextureView();
        }
        @Override public com.mojang.renderpearl.api.pipeline.RenderPipeline guiPipeline() {
            return renderType(Font.DisplayMode.NORMAL).pipeline();
        }
        @Override public void renderSprite(Matrix4fc matrix, VertexConsumer consumer, int light,
                                           float offsetX, float offsetY, float z, int tint) {
            float x0 = x + offsetX, x1 = x0 + width, y0 = top() + offsetY, y1 = y0 + 8;
            consumer.addVertex(matrix, x0, y0, z).setColor(0).setUv(0, 0).setLight(light);
            consumer.addVertex(matrix, x0, y1, z).setColor(0).setUv(0, 1).setLight(light);
            consumer.addVertex(matrix, x1, y1, z).setColor(0).setUv(1, 1).setLight(light);
            consumer.addVertex(matrix, x1, y0, z).setColor(0).setUv(1, 0).setLight(light);
        }
    }
}
