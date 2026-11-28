package at.petrak.hexcasting.client.guidebook;

import java.util.ArrayList;
import java.util.List;

/** Lossless text ranges for a visual first leaf followed by ordinary continuation leaves. */
final class GuidebookPageLayout {
    record Lines(int from, int to) {}
    private GuidebookPageLayout() {}

    static List<Lines> paginate(int lineCount, int firstCapacity, int continuationCapacity) {
        if (lineCount < 0 || firstCapacity < 0 || continuationCapacity <= 0) throw new IllegalArgumentException("invalid guidebook text bounds");
        var result = new ArrayList<Lines>();
        int firstEnd = Math.min(lineCount, firstCapacity);
        result.add(new Lines(0, firstEnd));
        for (int from = firstEnd; from < lineCount; from += continuationCapacity)
            result.add(new Lines(from, Math.min(lineCount, from + continuationCapacity)));
        return List.copyOf(result);
    }
}
