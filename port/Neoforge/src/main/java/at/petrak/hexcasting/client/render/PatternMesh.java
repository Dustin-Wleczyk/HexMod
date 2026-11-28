package at.petrak.hexcasting.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.world.phys.Vec2;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/** Immutable triangle output for the original renderer's extraction/submission split. */
public final class PatternMesh {
    public enum Mode { TRIANGLES, TRIANGLE_FAN, QUADS }
    public record Vertex(float x,float y,float z,int color) {}
    private final List<Vertex> triangles=new ArrayList<>();
    public List<Vertex> snapshot(){return Collections.unmodifiableList(new ArrayList<>(triangles));}
    public void addTransformed(List<Vertex> vertices, Matrix4f transform){
        var point=new Vector3f();
        for(var vertex:vertices){
            transform.transformPosition(vertex.x(),vertex.y(),vertex.z(),point);
            triangles.add(new Vertex(point.x,point.y,point.z,vertex.color()));
        }
    }
    public Buffer begin(Mode mode){return new Buffer(mode);}
    public final class Buffer {
        private final Mode mode;
        private final List<Vertex> vertices=new ArrayList<>();
        private final Vector3f point=new Vector3f();
        private boolean finished;
        private Buffer(Mode mode){this.mode=mode;}
        public void vertex(int color,Vec2 point,float z,Matrix4f transform){
            if(finished)throw new IllegalStateException("Pattern buffer already finished");
            var p=transform.transformPosition(point.x,point.y,z,this.point);
            vertices.add(new Vertex(p.x,p.y,p.z,color));
        }
        public void finish(){
            if(finished)throw new IllegalStateException("Pattern buffer already finished");
            finished=true;
            switch(mode){
                case TRIANGLES -> {
                    if(vertices.size()%3!=0)throw new IllegalStateException("Incomplete pattern triangle");
                    // ArrayList.addAll makes a temporary Object[] for every stroke buffer.
                    for(var vertex:vertices)triangles.add(vertex);
                }
                case TRIANGLE_FAN -> {
                    for(int i=2;i<vertices.size();i++)triangle(0,i-1,i);
                }
                case QUADS -> {
                    if(vertices.size()%4!=0)throw new IllegalStateException("Incomplete pattern quad");
                    for(int i=0;i<vertices.size();i+=4){triangle(i,i+1,i+2);triangle(i,i+2,i+3);}
                }
            }
        }
        private void triangle(int a,int b,int c){triangles.add(vertices.get(a));triangles.add(vertices.get(b));triangles.add(vertices.get(c));}
    }
}
