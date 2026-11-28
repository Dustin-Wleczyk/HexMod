package at.petrak.hexcasting.client.render;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.mod.HexConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec2;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Original dynamic rendering path, targeting immutable geometry instead of immediate GL calls. */
public final class PatternRenderer {
    private static final int MAX_CACHED_MESHES = 256;
    private static volatile boolean useStaticMeshCache = true;
    private record MeshKey(List<Vec2> points, Set<Integer> duplicates, String settingsName,
                           PatternSettings.PositionSettings position, PatternSettings.StrokeSettings stroke,
                           PatternSettings.ZappySettings zappy, long seedBits, PatternColors colors,
                           boolean control, boolean inverted) {}
    private static final Map<MeshKey, List<PatternMesh.Vertex>> STATIC_MESH_CACHE =
        Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<MeshKey, List<PatternMesh.Vertex>> eldest) {
                return size() > MAX_CACHED_MESHES;
            }
        });

    private PatternRenderer(){}
    public static void renderPattern(HexPattern pattern,PoseStack pose,PatternSettings settings,PatternColors colors,double seed,int resolution,PatternMesh mesh,boolean control){
        renderPattern(HexPatternLike.of(pattern),pose,settings,colors,seed,mesh,control,HexConfig.client().ctrlTogglesOffStrokeOrder());
    }
    public static void renderPattern(HexPatternLike pattern,PoseStack pose,PatternSettings settings,PatternColors colors,double seed,PatternMesh mesh,boolean control,boolean inverted){
        if (settings.getSpeed() == 0 && useStaticMeshCache) {
            var key = new MeshKey(List.copyOf(pattern.getNonZappyPoints()), Set.copyOf(pattern.getDups()), settings.getName(),
                settings.posSets, settings.strokeSets, settings.zapSets, Double.doubleToLongBits(seed), colors, control, inverted);
            var cached = STATIC_MESH_CACHE.get(key);
            if (cached == null) {
                var localMesh = new PatternMesh();
                renderUncached(pattern, new PoseStack(), settings, colors, seed, localMesh, control, inverted);
                cached = localMesh.snapshot();
                STATIC_MESH_CACHE.put(key, cached);
            }
            mesh.addTransformed(cached, pose.last().pose());
            return;
        }
        renderUncached(pattern, pose, settings, colors, seed, mesh, control, inverted);
    }

    private static void renderUncached(HexPatternLike pattern,PoseStack pose,PatternSettings settings,PatternColors colors,double seed,PatternMesh mesh,boolean control,boolean inverted){
        var staticPoints=HexPatternPoints.getStaticPoints(pattern,settings,seed);
        List<Vec2> points;
        // Preserve the original cache-miss/dynamic path. Optional raster caching remains separate work.
        if(settings.getSpeed()==0)points=staticPoints.zappyPoints;
        else{
            var lines=pattern.getNonZappyPoints();
            Set<Integer> dups=RenderLib.findDupIndices(lines);
            points=RenderLib.makeZappy(lines,dups,settings.getHops(),settings.getVariance(),settings.getSpeed(),settings.getFlowIrregular(),settings.getReadabilityOffset(),settings.getLastSegmentProp(),seed);
        }
        var renderPoints=staticPoints.scaleVecs(points);
        boolean glowy= settings.getName().equals("inlineglowy");
        if(ARGB.alpha(colors.outerEndColor())!=0&&ARGB.alpha(colors.outerStartColor())!=0)
            RenderLib.drawLineSeq(pose.last().pose(),renderPoints,(float)settings.getOuterWidth(staticPoints.finalScale),colors.outerStartColor(),colors.outerEndColor(),new VCDrawHelper.Basic(mesh,.0005f,control,inverted));
        if(ARGB.alpha(colors.innerEndColor())!=0&&ARGB.alpha(colors.innerStartColor())!=0)
            RenderLib.drawLineSeq(pose.last().pose(),renderPoints,(float)settings.getInnerWidth(staticPoints.finalScale),colors.innerStartColor(),colors.innerEndColor(),new VCDrawHelper.Basic(mesh,glowy?1:.001f,control,inverted));
        if(ARGB.alpha(colors.startingDotColor())!=0)
            RenderLib.drawSpot(pose.last().pose(),staticPoints.dotsScaled.getFirst(),(float)settings.getStartDotRadius(staticPoints.finalScale),colors.startingDotColor(),new VCDrawHelper.Basic(mesh,.0011f,control,inverted));
        if(ARGB.alpha(colors.gridDotsColor())!=0)
            for(int i=1;i<staticPoints.dotsScaled.size();i++)
                RenderLib.drawSpot(pose.last().pose(),staticPoints.dotsScaled.get(i),(float)settings.getGridDotsRadius(staticPoints.finalScale),colors.gridDotsColor(),new VCDrawHelper.Basic(mesh,.0011f,control,inverted));
    }
    /** Enables or disables reuse of immutable meshes for non-animated patterns. */
    public static boolean toggleStaticMeshCache() {
        useStaticMeshCache = !useStaticMeshCache;
        return useStaticMeshCache;
    }
    /** Drops cached static meshes so changed rendering code/settings are rebuilt on next use. */
    public static void clearStaticMeshCache() { STATIC_MESH_CACHE.clear(); }
    public static boolean isStaticMeshCacheEnabled() { return useStaticMeshCache; }
    static int cachedStaticMeshCount(){return STATIC_MESH_CACHE.size();}
    public static boolean shouldDoStrokeGradient(){return GuiPatternMesh.controlDown();}
}
