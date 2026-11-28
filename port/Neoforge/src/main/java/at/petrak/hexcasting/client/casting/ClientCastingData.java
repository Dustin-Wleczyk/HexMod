package at.petrak.hexcasting.client.casting;
import at.petrak.hexcasting.api.client.ClientCastingStack;
import net.minecraft.world.entity.player.Player;
import java.util.Map;
import java.util.WeakHashMap;
/** Client-only adapter for the original per-player spiral state. */
public final class ClientCastingData {
    private static final Map<Player, ClientCastingStack> STACKS = new WeakHashMap<>();
    public static ClientCastingStack get(Player player) { return STACKS.computeIfAbsent(player, ignored -> new ClientCastingStack()); }
    public static void tick() { STACKS.values().forEach(ClientCastingStack::tick); }
}
