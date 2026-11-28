package at.petrak.hexcasting.interop.modonomicon;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.forge.network.MsgGuideVisibilityS2C;
import at.petrak.hexcasting.forge.network.MsgGuideRecentEntriesS2C;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.bookstate.BookVisualStateManager;
import com.klikli_dev.modonomicon.bookstate.visual.BookVisibilitySnapshots;
import com.klikli_dev.modonomicon.data.BookDataManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class HexModonomicon {
    public static final Identifier BOOK_ID = HexAPI.modLoc("thehexbook");
    private static final Map<ServerPlayer, VisibilitySync> LAST_SYNC = new WeakHashMap<>();

    private record VisibilitySync(Book book, MsgGuideVisibilityS2C conditions, BookVisibilitySnapshots visible) {}

    private HexModonomicon() {}

    public static void register() {
        HexGuideVisibility.register();
        HexGuidePage.register();
        HexConditionalCraftingPage.register();
        NeoForge.EVENT_BUS.addListener(HexModonomicon::syncVisibility);
    }

    private static void syncVisibility(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 5 != 0
            || !player.connection.hasChannel(MsgGuideVisibilityS2C.TYPE)) return;

        var completed = new HashSet<String>();
        var flags = new HashSet<String>();
        var data = BookDataManager.get();
        if (!data.areBooksBuilt()) return;
        var book = data.getBook(BOOK_ID);
        if (book != null) {
            for (var category : book.getCategories().values()) {
                collect(player, category.getCondition(), completed, flags);
                for (var entry : category.getEntries().values()) {
                    collect(player, entry.getCondition(), completed, flags);
                    for (var page : entry.getPages()) collect(player, page.getCondition(), completed, flags);
                }
            }
        }
        var snapshot = new MsgGuideVisibilityS2C(java.util.Set.copyOf(completed), java.util.Set.copyOf(flags));
        var previous = LAST_SYNC.get(player);
        if (previous != null && previous.book() == book && snapshot.equals(previous.conditions())) return;

        var visible = book == null || book.hasBuildFailed() ? null : BookVisibilitySnapshots.collect(player, book);
        LAST_SYNC.put(player, new VisibilitySync(book, snapshot, visible));
        if (visible != null) {
            var before = previous == null || previous.visible() == null ? visible : previous.visible();
            var visualState = BookVisualStateManager.get();
            visualState.updateVisibilityDrivenUnread(player, book, before, visible);
            visualState.syncFor(player);
        }
        PacketDistributor.sendToPlayer(player, snapshot);
        if (player.connection.hasChannel(MsgGuideRecentEntriesS2C.TYPE)) {
            var recent = visible == null ? List.<Identifier>of() : BookVisualStateManager.get()
                .getSaveDataFor(player).getUnlockTimestamps(player.getUUID(), book).entrySet().stream()
                .filter(entry -> visible.entries().contains(entry.getKey()))
                .sorted(Map.Entry.<Identifier, Long>comparingByValue(Comparator.reverseOrder())
                    .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey)
                .limit(MsgGuideRecentEntriesS2C.MAX_ENTRIES)
                .toList();
            PacketDistributor.sendToPlayer(player, new MsgGuideRecentEntriesS2C(recent));
        }
    }

    private static void collect(ServerPlayer player, Object condition, HashSet<String> completed, HashSet<String> flags) {
        if (!(condition instanceof HexGuideVisibility rule)) return;
        if (!rule.flag.isEmpty() && rule.flagEnabled()) flags.add(rule.flag);
        if (!rule.advancement.isEmpty() && HexGuideVisibility.completed(player, Identifier.parse(rule.advancement))) {
            completed.add(rule.advancement);
        }
    }
}
