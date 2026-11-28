package at.petrak.hexcasting.client.guidebook;

import java.util.Map;

/** Keeps a reader in the same entry when earlier advancement-gated content changes length. */
final class GuidebookLocation {
    private GuidebookLocation() {}
    record ReadingPoint(String key, int pageOffset, int leafOffset) {}
    static ReadingPoint capture(int page, int leafOffset, Map<String,Integer> locations) {
        return locations.entrySet().stream().filter(e -> e.getValue() <= page)
            .max(Map.Entry.<String,Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
            .map(e -> new ReadingPoint(e.getKey(), page-e.getValue(), Math.max(0,leafOffset))).orElse(null);
    }
    static int resolve(ReadingPoint point, Map<String,Integer> locations, int pageCount) {
        if (point == null || pageCount <= 0) return 0;
        var start=locations.get(point.key());
        if (start == null) return 0; // Hidden entries must not restore a neighboring entry.
        int end=locations.values().stream().filter(p -> p>start).min(Integer::compare).orElse(pageCount);
        return Math.max(0,Math.min(start+point.pageOffset(),end-1));
    }
    static int remap(int page, Map<String,Integer> before, Map<String,Integer> after, int pageCount) {
        var location=before.entrySet().stream().filter(e->e.getValue()<=page)
            .max(Map.Entry.comparingByValue()).orElse(null);
        if(location==null||pageCount<=0)return 0;
        var start=after.get(location.getKey());
        if(start==null)return 0; // A newly hidden secret entry must not expose a neighboring body.
        int end=after.values().stream().filter(p->p>start).min(Integer::compare).orElse(pageCount);
        return Math.max(0,Math.min(start+page-location.getValue(),end-1));
    }
}
