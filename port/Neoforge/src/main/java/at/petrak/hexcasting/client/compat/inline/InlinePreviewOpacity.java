package at.petrak.hexcasting.client.compat.inline;

import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Carries only Inline previews' alpha to the native PIP composite, without changing entity materials. */
public final class InlinePreviewOpacity {
    private static final ThreadLocal<Integer> SUBMISSION_ALPHA=new ThreadLocal<>();
    private static final Map<PictureInPictureRenderState,Integer> ALPHAS=Collections.synchronizedMap(new WeakHashMap<>());
    private InlinePreviewOpacity() {}
    public static void submit(int color,Runnable submission) {
        var previous=SUBMISSION_ALPHA.get();
        SUBMISSION_ALPHA.set(color>>>24);
        try {submission.run();}
        finally {if(previous==null)SUBMISSION_ALPHA.remove();else SUBMISSION_ALPHA.set(previous);}
    }
    public static PictureInPictureRenderState mark(PictureInPictureRenderState state) {
        var alpha=SUBMISSION_ALPHA.get();if(alpha!=null)ALPHAS.put(state,alpha);
        return state;
    }
    public static Integer alpha(PictureInPictureRenderState state) {return ALPHAS.get(state);}
    /** Native PIP textures already contain premultiplied RGB; fade RGB and alpha together. */
    public static int compositeColor(int alpha) {return (alpha<<24)|(alpha<<16)|(alpha<<8)|alpha;}
}
