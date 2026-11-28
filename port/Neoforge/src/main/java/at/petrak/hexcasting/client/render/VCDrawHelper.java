package at.petrak.hexcasting.client.render;

import net.minecraft.world.phys.Vec2;
import org.joml.Matrix4f;

/** Original triangle emission contract adapted to extraction; GPU submission is independent. */
public interface VCDrawHelper {
    PatternMesh.Buffer vcSetupAndSupply(PatternMesh.Mode mode);
    void vertex(PatternMesh.Buffer buffer,int color,Vec2 position,Matrix4f transform);
    void vcEndDrawer(PatternMesh.Buffer buffer);
    boolean isControlDown();
    boolean ctrlTogglesOffStrokeOrder();

    record Basic(PatternMesh mesh,float z,boolean isControlDown,boolean ctrlTogglesOffStrokeOrder) implements VCDrawHelper {
        public Basic(PatternMesh mesh,float z,boolean controlDown){
            this(mesh,z,controlDown,at.petrak.hexcasting.api.mod.HexConfig.client().ctrlTogglesOffStrokeOrder());
        }
        @Override public PatternMesh.Buffer vcSetupAndSupply(PatternMesh.Mode mode){return mesh.begin(mode);}
        @Override public void vertex(PatternMesh.Buffer buffer,int color,Vec2 position,Matrix4f transform){buffer.vertex(color,position,z,transform);}
        @Override public void vcEndDrawer(PatternMesh.Buffer buffer){buffer.finish();}
    }
}
