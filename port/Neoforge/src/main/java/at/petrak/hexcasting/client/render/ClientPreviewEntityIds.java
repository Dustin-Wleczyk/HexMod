package at.petrak.hexcasting.client.render;

import net.minecraft.world.entity.Entity;
import java.util.concurrent.atomic.AtomicInteger;

/** Non-world UI entities need IDs for native item-model rendering on26.3. */
public final class ClientPreviewEntityIds {
    private static final AtomicInteger NEXT_ID=new AtomicInteger(-1);
    private ClientPreviewEntityIds() {}
    public static Entity assign(Entity entity) {
        entity.setId(NEXT_ID.getAndDecrement());
        return entity;
    }
}
