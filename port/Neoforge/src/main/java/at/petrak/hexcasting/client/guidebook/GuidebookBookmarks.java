package at.petrak.hexcasting.client.guidebook;

import com.google.gson.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

/** Bounded client preferences, independent of screens, registries, levels and server saves. */
final class GuidebookBookmarks {
    // Original UI permits insertion while size <= MAX_BOOKMARKS (10), hence eleven tabs.
    static final int LIMIT=11;
    private static final int MAX_BOOKS=32,MAX_BYTES=131072;
    record Bookmark(String entry,int spread) {
        Bookmark {
            if(entry==null||entry.length()>256||!entry.matches("entry/[a-z0-9_./:-]+")||spread<0||spread>4095)
                throw new IllegalArgumentException("invalid bookmark");
        }
    }
    private final Path file;
    private final Map<String,List<Bookmark>> books=new LinkedHashMap<>();
    private boolean writable=true;
    GuidebookBookmarks(Path file){this.file=file;load();}
    List<Bookmark> list(String book){return List.copyOf(books.getOrDefault(book,List.of()));}
    boolean add(String book,Bookmark mark){
        if(!validBook(book)||!writable)return false;
        var old=list(book);if(old.contains(mark)||old.size()>=LIMIT||!books.containsKey(book)&&books.size()>=MAX_BOOKS)return false;
        var next=new ArrayList<>(old);next.add(mark);return change(book,next);
    }
    boolean remove(String book,Bookmark mark){var next=new ArrayList<>(list(book));if(!writable||!next.remove(mark))return false;return change(book,next);}
    private boolean change(String book,List<Bookmark> next){
        var old=books.get(book);if(next.isEmpty())books.remove(book);else books.put(book,List.copyOf(next));
        try{save();return true;}catch(IOException e){if(old==null)books.remove(book);else books.put(book,old);org.slf4j.LoggerFactory.getLogger(GuidebookBookmarks.class).warn("Could not save guidebook bookmarks",e);return false;}
    }
    static boolean available(Bookmark mark,Map<String,Integer> locations,Set<String> unlocked){return unlocked.contains(mark.entry())&&locations.containsKey(mark.entry());}
    static int target(Bookmark mark,Map<String,Integer> locations,Set<String> unlocked,int[] firstLeaf,int totalLeaves){
        if(!available(mark,locations,unlocked))return -1;
        int page=locations.get(mark.entry());if(page<0||page>=firstLeaf.length)return -1;
        int next=locations.entrySet().stream().filter(e->e.getValue()>page).mapToInt(Map.Entry::getValue).min().orElse(firstLeaf.length);
        int end=next<firstLeaf.length?firstLeaf[next]:totalLeaves;
        return Math.min((firstLeaf[page]&~1)+mark.spread()*2,Math.max(firstLeaf[page],end-1))&~1;
    }
    private static boolean validBook(String book){return book!=null&&book.length()<=256&&book.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");}
    private void load(){
        if(!Files.exists(file))return;
        try{
            if(Files.size(file)>MAX_BYTES)throw new IOException("bookmark preferences exceed bound");
            var root=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            if(root.get("version").getAsInt()!=1)throw new IOException("unsupported bookmark preferences version");
            var stored=root.getAsJsonObject("books");
            for(var entry:stored.entrySet()){
                if(books.size()>=MAX_BOOKS)break;
                if(!validBook(entry.getKey())||!entry.getValue().isJsonArray())continue;
                var marks=new ArrayList<Bookmark>();
                for(var value:entry.getValue().getAsJsonArray()){
                    if(marks.size()>=LIMIT)break;
                    try{var obj=value.getAsJsonObject();var number=obj.get("spread");if(number==null||!number.isJsonPrimitive()||!number.getAsJsonPrimitive().isNumber()||number.getAsDouble()!=number.getAsInt())continue;var mark=new Bookmark(obj.get("entry").getAsString(),number.getAsInt());if(!marks.contains(mark))marks.add(mark);}catch(RuntimeException ignored){}
                }
                if(!marks.isEmpty())books.put(entry.getKey(),List.copyOf(marks));
            }
        }catch(IOException|RuntimeException e){books.clear();writable=false;org.slf4j.LoggerFactory.getLogger(GuidebookBookmarks.class).warn("Ignoring unreadable bookmark preferences without overwriting them",e);}
    }
    private void save()throws IOException{
        var root=new JsonObject();root.addProperty("version",1);var data=new JsonObject();
        books.forEach((key,marks)->{var array=new JsonArray();for(var mark:marks){var item=new JsonObject();item.addProperty("entry",mark.entry());item.addProperty("spread",mark.spread());array.add(item);}data.add(key,array);});root.add("books",data);
        var text=new GsonBuilder().setPrettyPrinting().create().toJson(root);if(text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>MAX_BYTES)throw new IOException("bookmark preferences exceed bound");
        Files.createDirectories(file.getParent());var temporary=Files.createTempFile(file.getParent(),"hex-bookmarks-",".tmp");
        try{Files.writeString(temporary,text);try{Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(temporary);}
    }
}
