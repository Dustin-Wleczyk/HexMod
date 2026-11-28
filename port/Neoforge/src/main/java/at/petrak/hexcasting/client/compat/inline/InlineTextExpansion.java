package at.petrak.hexcasting.client.compat.inline;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import java.util.*;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import at.petrak.hexcasting.api.text.HexPatternText;
import at.petrak.hexcasting.api.text.HexEntityText;

/** Match whole text, retain original surrounding styles, and never reparse escaped output. */
public final class InlineTextExpansion {
    private static final ThreadLocal<Boolean> EXPANDED=ThreadLocal.withInitial(()->false);
    private InlineTextExpansion() {}
    public static boolean expanded(){return EXPANDED.get();}
    public static <T>T withExpanded(Supplier<T> action){
        boolean previous=EXPANDED.get();EXPANDED.set(true);
        try{return action.get();}finally{if(previous)EXPANDED.set(true);else EXPANDED.remove();}
    }
    private record ExpandedPiece(FormattedText text) implements FormattedText {
        @Override public <T>Optional<T> visit(ContentConsumer<T> consumer){return withExpanded(()->text.visit(consumer));}
        @Override public <T>Optional<T> visit(StyledContentConsumer<T> consumer,Style style){return withExpanded(()->text.visit(consumer,style));}
    }
    public static FormattedText piece(FormattedText text){return text instanceof ExpandedPiece?text:new ExpandedPiece(text);}

    /** Replacement glyph inherits the style at its original match start, as original Inline does. */
    public static FormattedText transform(FormattedText input,Style initialStyle,UnaryOperator<String> replacement){
        if(input instanceof ExpandedPiece)return input;
        var text=new StringBuilder();var styles=new ArrayList<Style>();
        input.visit((style,part)->{text.append(part);styles.addAll(Collections.nCopies(part.length(),style));return Optional.empty();},initialStyle);
        String full=text.toString();var ranges=new TreeMap<Integer,Integer>();
        java.util.function.BiConsumer<Integer,Integer> collect=(start,end)->ranges.merge(start,end,Math::max);
        HexPatternText.visitMarkerRanges(full,collect);HexEntityText.visitMarkerRanges(full,collect);
        var parts=new ArrayList<FormattedText>();int cursor=0;boolean changed=false;
        for(var range:ranges.entrySet()){
            int start=range.getKey(),end=range.getValue();if(start<cursor)continue;
            String raw=full.substring(start,end),value=replacement.apply(raw);if(value.equals(raw))continue;
            appendLiteral(parts,full,styles,cursor,start);
            var style=styles.get(start);
            if(value.codePointCount(0,value.length())==1)style=InlinePatternGlyphs.interactionStyle(value.codePointAt(0),style);
            parts.add(FormattedText.of(value,style));cursor=end;changed=true;
        }
        if(!changed)return input;
        appendLiteral(parts,full,styles,cursor,full.length());return piece(FormattedText.composite(parts));
    }
    private static void appendLiteral(List<FormattedText> output,String text,List<Style> styles,int start,int end){
        while(start<end){int next=start+1;while(next<end&&styles.get(next).equals(styles.get(start)))next++;
            output.add(FormattedText.of(text.substring(start,next),styles.get(start)));start=next;
        }
    }
}
